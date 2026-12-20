import {
  BUS_ROUTES,
  CAMPUS_CLUBS,
  EMERGENCY_CONTACTS,
  FACULTY_DIRECTORY,
  FIRST_DAY_ESSENTIALS,
  MEAL_MENUS,
  ROOMS,
  findNextClassIndex,
  getTimetableFor,
} from '../data/campusData';

export const QUICK_REPLIES = [
  { id: 'timetable', label: "Today's Timetable", prompt: "What is today's timetable for my section?" },
  { id: 'canteen', label: 'Canteen Menu', prompt: "What's on the canteen and mess menu today?" },
  { id: 'bus', label: 'Bus Timings', prompt: 'Show me bus timings and night shuttle info.' },
  { id: 'exam', label: 'Exam Cell', prompt: 'Where is the Exam Cell and how does grading work?' },
  { id: 'wifi', label: 'Wi-Fi & ERP', prompt: 'How do I connect to CampusNet-5G Wi-Fi?' },
  { id: 'clubs', label: 'Clubs & Fests', prompt: 'Which fresher clubs are recruiting right now?' },
];

export function generateCampusReply(query, profile) {
  const q = query.trim().toLowerCase();
  const branch = profile.branch || 'CSE';
  const section = profile.section || 'A';
  const housing = profile.housing || 'Day Scholar';
  const isHosteler = housing === 'Hosteler';

  const roomMatch = ROOMS.find(
    (r) => q.includes(r.code.toLowerCase()) || q.includes(r.code.toLowerCase().replace('-', ''))
  );
  if (roomMatch) {
    return {
      text: `📍 **${roomMatch.code} — ${roomMatch.name}**\nBuilding: ${roomMatch.building} (${roomMatch.floor})\nType: ${roomMatch.type}\n\nHow to get there: ${roomMatch.directions}`,
      tag: 'Room Finder',
      needsEscalation: false,
    };
  }

  if (q.includes('timetable') || q.includes('class') || q.includes('schedule') || q.includes('period')) {
    const slots = getTimetableFor(branch, section);
    const nextIdx = findNextClassIndex(slots);
    const next = slots[nextIdx];
    const list = slots.map((s, i) => `${i === nextIdx ? '→ ' : '• '}${s.time}: ${s.subject} (${s.room})`).join('\n');
    return {
      text: `🗓️ **Today's Timetable (${branch} • Sec ${section})**\nNext up: **${next.subject}** at ${next.time} in ${next.room}.\n\n${list}`,
      tag: "Today's Timetable",
      needsEscalation: false,
    };
  }

  if (q.includes('canteen') || q.includes('menu') || q.includes('food') || q.includes('mess') || q.includes('lunch') || q.includes('breakfast') || q.includes('dinner')) {
    const menuLines = MEAL_MENUS.map((m) =>
      isHosteler
        ? `• **${m.meal}** (${m.time}): Mess — ${m.mess.slice(0, 3).join(', ')}`
        : `• **${m.meal}** (${m.time}): Canteen — ${m.canteen.join(', ')}`
    ).join('\n');
    return {
      text: `🍽️ **Starlight ${isHosteler ? 'Hosteler Mess' : 'Canteen'} Menu**\nOpen 7:00 AM – 10:30 PM (UPI accepted).\n\n${menuLines}`,
      tag: 'Canteen Menu',
      needsEscalation: false,
    };
  }

  if (q.includes('bus') || q.includes('shuttle') || q.includes('transport') || q.includes('route')) {
    const routes = isHosteler
      ? BUS_ROUTES.slice(3)
      : BUS_ROUTES.slice(0, 3);
    const lines = routes
      .map((r) => `• **${r.name}** (${r.status}): ${r.morning} / ${r.evening}\n  Stops: ${r.stops.join(' → ')}`)
      .join('\n');
    const note = isHosteler
      ? 'As a **Hosteler**, the Campus Night Shuttle loops every 15 mins between Library, CS Atrium, Canteen, and Maple/Cedar Hostels until 10:15 PM!'
      : 'As a **Day Scholar**, remember to collect your Bus Pass & Route Tag from the Transport Desk (Admin Block).';
    return {
      text: `🚌 **Bus Timings & Transport**\n${note}\n\n${lines}`,
      tag: 'Bus Timings',
      needsEscalation: false,
    };
  }

  if (q.includes('exam') || q.includes('grade') || q.includes('grading') || q.includes('sgpa') || q.includes('cgpa') || q.includes('credit') || q.includes('attendance')) {
    const grading = FIRST_DAY_ESSENTIALS.find((t) => t.id === 'grading');
    const attendance = FIRST_DAY_ESSENTIALS.find((t) => t.id === 'attendance');
    return {
      text: `🎓 **Exam Cell & Grading (EXM-105, Admin Block 1F)**\nHours: Mon–Fri 9:00 AM – 5:30 PM\n\n• **${grading.badge}:** ${grading.summary}\n• **Grade Scale:** ${grading.bullets[0]}\n• **Attendance:** ${attendance.summary}`,
      tag: 'Exam Cell',
      needsEscalation: false,
    };
  }

  if (q.includes('wifi') || q.includes('wi-fi') || q.includes('internet') || q.includes('erp') || q.includes('email')) {
    const wifi = FIRST_DAY_ESSENTIALS.find((t) => t.id === 'wifi');
    return {
      text: `📶 **CampusNet-5G Wi-Fi & ERP Setup**\n${wifi.bullets.map((b) => `• ${b}`).join('\n')}\n\nNeed password help? Visit the IT Helpdesk in the **Turing CS Atrium**.`,
      tag: 'Wi-Fi & ERP',
      needsEscalation: false,
    };
  }

  if (q.includes('club') || q.includes('society') || q.includes('fest') || q.includes('recruit')) {
    const list = CAMPUS_CLUBS.map((c) => `• **${c.name}** (${c.category}) — ${c.deadline} • ${c.meeting}`).join('\n');
    return {
      text: `✨ **Clubs Recruiting Right Now**\n${list}\n\nOpen the **Community** tab to tap Interested and bookmark meetings!`,
      tag: 'Clubs & Fests',
      needsEscalation: false,
    };
  }

  if (q.includes('faculty') || q.includes('hod') || q.includes('teacher') || q.includes('prof') || q.includes('advisor')) {
    const match = FACULTY_DIRECTORY.find((f) => f.dept.toLowerCase().includes(branch.toLowerCase())) || FACULTY_DIRECTORY[0];
    return {
      text: `👩‍🏫 **Key Contact for ${branch}**\n• **${match.name}** — ${match.role}\n• Cabin: ${match.cabin} (${match.hours})\n• Email: ${match.email}\n\nSearch all professors in **Guide → Academics → Faculty**.`,
      tag: 'Faculty',
      needsEscalation: false,
    };
  }

  if (q.includes('sos') || q.includes('emergency') || q.includes('security') || q.includes('medical') || q.includes('ambulance') || q.includes('ragging') || q.includes('counsel')) {
    const top = EMERGENCY_CONTACTS.slice(0, 3).map((c) => `• **${c.title}:** ${c.phone}`).join('\n');
    return {
      text: `🆘 **Emergency & Safety Hub**\n${top}\n\nTap the red **SOS** button in the top bar anytime for one-tap calling and confidential counseling details.`,
      tag: 'SOS Hub',
      needsEscalation: false,
    };
  }

  if (q.includes('hi') || q.includes('hello') || q.includes('hey')) {
    return {
      text: `Hey there, ${branch} Fresher! 👋 I'm tailored to **Section ${section} • ${housing}**. Try tapping a quick-reply chip below or ask me about any room code (like **CS-304**), Wi-Fi, grading, canteens, or buses!`,
      tag: 'Welcome',
      needsEscalation: false,
    };
  }

  return {
    text: `I couldn't find an exact match for *"${query.trim()}"* in the offline campus handbook yet. You can try asking about **CS-304**, **Today's Timetable**, **Canteen Menu**, **Bus Timings**, **Exam Cell**, **Wi-Fi**, or **Clubs** — or tap **Escalate to Mentor** below so a senior coordinator can help!`,
    tag: 'Needs Mentor',
    needsEscalation: true,
  };
}
