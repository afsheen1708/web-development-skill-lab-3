const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_EMAIL = "afsheenmd200@gmail.com";
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("lost_found").where("visibility", "==", "CAMPUS").get());
  await assertFails(unauthDb.collection("announcements").where("visibility", "==", "CAMPUS").get());
  await assertFails(unauthDb.collection("bot_queries").where("userId", "==", ALICE_UID).get());
});

test("User profile isolation and RBAC privilege escalation protection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@campus.edu", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@campus.edu", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice cannot self-assign ADMIN role on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      branch: "CSE",
      section: "A",
      residenceType: "HOSTELER",
      role: "ADMIN",
      verifiedStudent: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice can create STUDENT profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      branch: "CSE",
      section: "A",
      residenceType: "HOSTELER",
      role: "STUDENT",
      verifiedStudent: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice cannot escalate role on update or mutate createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      section: "B",
      residenceType: "DAY_SCHOLAR",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("Email spoofing test: unverified admin email is rejected", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    spoofDb.collection("announcements").doc("notice_1").set({
      authorId: "spoof_uid",
      title: "Fake Notice",
      body: "Spoofed",
      category: "URGENT",
      targetAudience: "ALL",
      visibility: "CAMPUS",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Checklist and chat subcollections scoped strictly to owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("checklist").doc("id_card").set({
      itemKey: "id_card",
      title: "Collect Student ID Card",
      category: "ADMISSION",
      completed: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("checklist").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("checklist").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").doc("msg_1").set({
      sender: "USER",
      text: "Where is CS-304?",
      quickTag: "Navigation",
      escalated: false,
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("chat_messages").get());
});

test("Lost & Found board query alignment, terminal lock, and ghost field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Ghost field `id` rejected
  await assertFails(
    aliceDb.collection("lost_found").doc("post_bad").set({
      id: "post_bad",
      authorId: ALICE_UID,
      authorName: "Alice",
      title: "Blue Bottle",
      description: "Left near CS block",
      location: "CS Block",
      postType: "LOST",
      status: "OPEN",
      contactHint: "Helpdesk",
      visibility: "CAMPUS",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid create
  await assertSucceeds(
    aliceDb.collection("lost_found").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      title: "Blue Bottle",
      description: "Left near CS block",
      location: "CS Block",
      postType: "LOST",
      status: "OPEN",
      contactHint: "Admin Desk",
      visibility: "CAMPUS",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered query matches rule; unfiltered fails
  await assertSucceeds(aliceDb.collection("lost_found").where("visibility", "==", "CAMPUS").get());
  await assertFails(aliceDb.collection("lost_found").get());

  // Bob cannot modify Alice's post
  await assertFails(bobDb.collection("lost_found").doc("post_1").update({ status: "RESOLVED", updatedAt: new Date(Date.now() - 500) }));

  // Alice resolves her post -> terminal lock blocks subsequent edits by Alice
  await assertSucceeds(aliceDb.collection("lost_found").doc("post_1").update({ status: "RESOLVED", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(aliceDb.collection("lost_found").doc("post_1").update({ status: "OPEN", updatedAt: new Date(Date.now() - 400) }));
});

test("Verified admin can publish announcements and answer escalated bot queries", async () => {
  const adminDb = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("announcements").doc("notice_1").set({
      authorId: "admin_1",
      title: "Orientation Day 1",
      body: "Welcome freshers at Main Auditorium!",
      category: "EVENT",
      targetAudience: "ALL",
      visibility: "CAMPUS",
      venue: "Main Auditorium",
      eventTime: "9:30 AM",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("announcements").where("visibility", "==", "CAMPUS").get());

  await assertSucceeds(
    aliceDb.collection("bot_queries").doc("q_1").set({
      userId: ALICE_UID,
      question: "How do I apply for hostel laundry pass?",
      branch: "CSE",
      residenceType: "HOSTELER",
      escalationChannel: "MENTOR_TICKET",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(aliceDb.collection("bot_queries").get());
  await assertSucceeds(aliceDb.collection("bot_queries").where("userId", "==", ALICE_UID).get());
  await assertSucceeds(adminDb.collection("bot_queries").get());
  await assertSucceeds(
    adminDb.collection("bot_queries").doc("q_1").update({
      status: "ANSWERED",
      adminReply: "Visit Hostel Warden Desk B between 4-6 PM with your ID card.",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
