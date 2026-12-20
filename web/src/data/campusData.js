export const BRANCHES = ['CSE', 'AI_DS', 'ECE', 'MECH', 'CIVIL'];
export const SECTIONS = ['A', 'B', 'C'];

export const MAP_PINS = [
  {
    id: 'cs_block',
    name: 'Turing CS & AI Block',
    shortCode: 'CS',
    category: 'ACADEMIC',
    mapX: 27,
    mapY: 30,
    hours: '7:30 AM – 8:00 PM',
    summary: 'Computer Science, AI & Data Science classrooms, coding labs, and HOD cabins.',
    floors: ['G: Atrium & Helpdesk', '1F: Lecture Halls CS-101..108', '2F: Innovation Labs', '3F: CS-301..308 & AI Wing'],
    amenities: ['Elevator', 'Restrooms', 'Water Cooler', 'Wi-Fi Zone'],
  },
  {
    id: 'ece_block',
    name: 'Tesla ECE & Mech Hub',
    shortCode: 'EC',
    category: 'LAB',
    mapX: 72,
    mapY: 26,
    hours: '8:00 AM – 7:00 PM',
    summary: 'Robotics Lab, Embedded Systems, IoT Studio, and Mechanical CAD Workshop.',
    floors: ['G: Robotics & CAD', '1F: EC-101..106', '2F: VLSI & IoT Labs'],
    amenities: ['3D Printers', 'Restrooms', 'Locker Bays'],
  },
  {
    id: 'library',
    name: 'Central Knowledge Library',
    shortCode: 'LIB',
    category: 'ACADEMIC',
    mapX: 50,
    mapY: 44,
    hours: '8:00 AM – 11:00 PM',
    summary: '4-floor quiet study pods, textbook bank, e-journal kiosks, and ID card desk.',
    floors: ['G: Issue Counter & ID Desk', '1F: Silent Reading', '2F: Reference & IEEE Pods'],
    amenities: ['AC Study Pods', 'Printing Kiosk', 'Restrooms'],
  },
  {
    id: 'auditorium',
    name: 'Aurora Main Auditorium',
    shortCode: 'AUD',
    category: 'AUDITORIUM',
    mapX: 22,
    mapY: 62,
    hours: '8:00 AM – 9:30 PM',
    summary: '1,200-seat orientation auditorium, cultural stage, and induction welcome hall.',
    floors: ['G: Main Hall & Foyer', '1F: Balcony & AV Booth'],
    amenities: ['Restrooms', 'Wheelchair Ramp', 'Foyer Snacks'],
  },
  {
    id: 'canteen',
    name: 'Starlight Canteen & Mess',
    shortCode: 'FOOD',
    category: 'FOOD',
    mapX: 53,
    mapY: 67,
    hours: '7:00 AM – 10:30 PM',
    summary: 'Fresh bowls, dosas, iced brew bar, and Hosteler Dining Hall on the upper terrace.',
    floors: ['G: Starlight Cafe & Food Court', '1F: Hosteler Mess Hall'],
    amenities: ['UPI Counters', 'Veg & Jain Kitchen', 'Drinking Water'],
  },
  {
    id: 'hostel',
    name: 'Maple & Cedar Hostels',
    shortCode: 'HST',
    category: 'HOSTEL',
    mapX: 80,
    mapY: 58,
    hours: '24/7 (Curfew 10:00 PM)',
    summary: 'First-year Maple (Girls) & Cedar (Boys) wings with warden office & laundry room.',
    floors: ['G: Warden Office & Study Lounge', '1F–4F: Twin-sharing Rooms'],
    amenities: ['24/7 Guard', 'Laundry', 'Medical First-Aid'],
  },
  {
    id: 'admin_exam',
    name: 'Admin, Exam Cell & ATM',
    shortCode: 'ADM',
    category: 'AMENITY',
    mapX: 48,
    mapY: 18,
    hours: '9:00 AM – 5:30 PM (ATM 24/7)',
    summary: 'Exam Cell (EXM-105), Fee Counter, Scholarship Desk, SBI/HDFC ATMs, and Main Gate Parking.',
    floors: ['G: Fee & ATM Plaza', '1F: Exam Cell EXM-105 & Registrar'],
    amenities: ['24/7 ATM', 'Bike Parking', 'Restrooms'],
  },
  {
    id: 'medical',
    name: 'Wellness & Medical Room',
    shortCode: 'MED',
    category: 'AMENITY',
    mapX: 75,
    mapY: 82,
    hours: '24/7 Duty Nurse • Doctor 9 AM–6 PM',
    summary: 'Campus infirmary, 24/7 ambulance bay, and confidential student counseling suite.',
    floors: ['G: Triage & Ambulance Bay', '1F: Counseling Suite'],
    amenities: ['24/7 Ambulance', 'Pharmacy Kit', 'Counselor'],
  },
];

export const ROOMS = [
  { code: 'CS-304', name: 'Algorithms & Data Structures Hall', building: 'Turing CS Block', floor: '3rd Floor, East Wing', type: 'Smart Lecture Room', directions: 'Take CS Lobby lift to 3F, turn right past the water fountain, 3rd door on left.' },
  { code: 'CS-101', name: 'First-Year Programming Studio', building: 'Turing CS Block', floor: '1st Floor, Atrium Side', type: 'Lecture + Live Coding', directions: 'Climb main atrium stairs to 1F; CS-101 is directly facing the glass landing.' },
  { code: 'AI-401', name: 'Neural Sandbox & GPU Lab', building: 'Turing CS Block', floor: '4th Floor, North Wing', type: 'Computer Lab', directions: 'Use North Stairwell or Lift B to 4F; swipe ID card at the glass lab door.' },
  { code: 'EC-202', name: 'Digital Circuits & IoT Lab', building: 'Tesla ECE Hub', floor: '2nd Floor, West Wing', type: 'Hardware Lab', directions: 'Enter Tesla Hub front porch, take stairs to 2F, turn left toward soldering bay.' },
  { code: 'ME-108', name: 'Engineering Graphics & CAD Studio', building: 'Tesla ECE Hub', floor: '1st Floor, South Wing', type: 'Drawing & CAD', directions: 'Ground lobby right corridor, climb 1 flight of stairs, second studio on right.' },
  { code: 'LIB-02', name: 'Fresher Textbook Bank & ID Counter', building: 'Central Library', floor: 'Ground Floor', type: 'Service Desk', directions: 'Walk through Library main revolving doors; desk is immediately to your left.' },
  { code: 'AUD-01', name: 'Aurora Induction Stage', building: 'Main Auditorium', floor: 'Ground Floor', type: 'Main Hall', directions: 'Enter via Aurora Plaza fountain arches; Doors A & B lead to front rows.' },
  { code: 'EXM-105', name: 'Controller of Examinations Cell', building: 'Admin Block', floor: '1st Floor', type: 'Admin Office', directions: 'Above ATM plaza; climb marble staircase to 1F, Room 105 has the teal notice board.' },
  { code: 'MED-01', name: '24/7 Infirmary & First Aid', building: 'Wellness Center', floor: 'Ground Floor', type: 'Medical Room', directions: 'Behind Starlight Canteen garden path, adjacent to the ambulance parking bay.' },
];

export const QR_WAYPOINTS = [
  {
    qrCode: 'QR-CS-LOBBY',
    spotName: 'Turing CS Block Ground Atrium',
    building: 'Turing CS & AI Block',
    floor: 'Ground Floor',
    nearbyStairs: 'Central Glass Staircase & Lift A (10m ahead)',
    routes: {
      'CS-304': 'Take Lift A to 3rd Floor → Turn Right → Pass CS-301 → CS-304 is 20 steps ahead on the left.',
      'CS-101': 'Climb Central Glass Staircase 1 flight → CS-101 is straight ahead!',
      'AI-401': 'Take Lift A to 4th Floor → Turn Left → Glass door at the end of North Wing.',
      'EXM-105': 'Exit CS Atrium North Door → Walk 90m past the Cherry Blossom Lawn → Admin Block 1F.',
      'MED-01': 'Exit CS East Door → Walk past Starlight Canteen → Green Wellness sign on right (3 min walk).',
    },
  },
  {
    qrCode: 'QR-LIB-ATRIUM',
    spotName: 'Central Library Main Foyer',
    building: 'Central Knowledge Library',
    floor: 'Ground Floor',
    nearbyStairs: 'Quiet Spiral Stairs (Left) & Service Lift (Right)',
    routes: {
      'LIB-02': "You're right here! Look 10 steps left of the security gate for the Textbook Bank.",
      'CS-304': 'Exit Library West Gate → Cross Quad fountain → Enter Turing CS Block → Lift A to 3F.',
      'EXM-105': 'Exit Library North Arch → 60m straight to Admin Block → Climb to 1st Floor.',
      'AUD-01': 'Exit Library South-West path → 2 min walk past the oak tree circle.',
    },
  },
  {
    qrCode: 'QR-HOSTEL-GATE',
    spotName: 'Maple & Cedar Hostel Main Arch',
    building: 'Hostel Plaza',
    floor: 'Ground Floor',
    nearbyStairs: 'Covered Walkway toward Starlight Canteen',
    routes: {
      'CS-304': 'Take Covered Walkway past Canteen → Cross Quad → Turing CS Block Lift A to 3F (5 min walk).',
      'MED-01': 'Turn South at Hostel Gate → 80m along garden lane to Wellness Center.',
      'EXM-105': 'Walk North behind Tesla Hub → Admin Plaza 1F (6 min walk).',
    },
  },
  {
    qrCode: 'QR-CANTEEN-PLAZA',
    spotName: 'Starlight Canteen & Food Court',
    building: 'Starlight Canteen',
    floor: 'Ground Terrace',
    nearbyStairs: 'Outer Terrace Stairs to Hosteler Mess (1F)',
    routes: {
      'CS-304': 'Walk North-West across Central Lawn → Enter Turing CS Block → 3F East Wing.',
      'AUD-01': 'Walk West along Cherry Blossom Avenue → Aurora Auditorium is 2 mins away.',
      'MED-01': 'Head South-East behind Canteen → Wellness & Medical Room is 90m ahead.',
    },
  },
];

export const CHECKLIST_TEMPLATES = [
  { id: 'id_card', title: 'Collect Smart Student ID Card', category: 'ADMISSION', detail: 'Required for library, lab entry & bus boarding.', spot: 'Library Ground Desk (LIB-02)' },
  { id: 'fee_receipt', title: 'Verify Semester Fee Receipt on ERP', category: 'ADMISSION', detail: 'Download stamped PDF for scholarship & exam cell.', spot: 'Admin Ground Counter' },
  { id: 'anti_ragging', title: 'Submit Anti-Ragging Affidavit', category: 'ADMISSION', detail: 'Upload UGC reference number to Student Portal.', spot: 'Student Affairs Desk' },
  { id: 'campus_email', title: 'Activate College Email & CampusNet Wi-Fi', category: 'TECH', detail: 'Login with rollno@campus.edu for 5G Wi-Fi.', spot: 'IT Helpdesk, CS Atrium' },
  { id: 'library_pass', title: 'Activate Library & Book Bank Membership', category: 'ACADEMIC', detail: 'Borrow up to 5 semester textbooks free.', spot: 'LIB-02 Counter' },
  { id: 'erp_timetable', title: 'Confirm Section Timetable & Biometric', category: 'ACADEMIC', detail: 'Check your section lab batch & attendance sync.', spot: 'Department Coordinator' },
  { id: 'hostel_biometric', title: 'Hostel Warden Check-in & Mess Bio-Scan', category: 'HOSTEL', detail: 'Register room key & curfew parent emergency number.', spot: 'Hostel Warden Office', hostelerOnly: true },
  { id: 'bus_pass', title: 'Collect Semester Bus Pass & Route Tag', category: 'HOSTEL', detail: 'Choose pickup stop and sync live bus alerts.', spot: 'Transport Desk, Admin Block', dayScholarOnly: true },
];

export const ORIENTATION_SCHEDULE = [
  { day: 'Day 1 • Mon', time: '09:30 AM – 11:00 AM', title: 'Vice-Chancellor Welcome & Campus Walk', speaker: 'Dr. Meera Nair (Dean Academics)', venue: 'Aurora Auditorium (AUD-01)', tip: 'Carry admission offer letter & wear smart casuals.' },
  { day: 'Day 1 • Mon', time: '02:00 PM – 04:00 PM', title: 'Department Icebreaker & Mentor Pairing', speaker: 'Prof. Aarav Kulkarni (HOD CSE)', venue: 'Turing CS-101 / Dept Halls', tip: 'Meet your senior buddy group & collect lab safety kit.' },
  { day: 'Day 2 • Tue', time: '10:00 AM – 12:30 PM', title: 'Credits, SGPA Grading & ERP Workshop', speaker: 'Exam Cell Team', venue: 'Aurora Auditorium (AUD-01)', tip: 'Bring phone/laptop to activate ERP & CampusNet-5G.' },
  { day: 'Day 3 • Wed', time: '11:00 AM – 01:30 PM', title: "Freshers' Club Fair & Cultural Jam", speaker: 'Student Council & Club Leads', venue: 'Central Quad & Canteen Plaza', tip: 'Explore 18+ tech, music, robotics & sports clubs!' },
  { day: 'Day 4 • Thu', time: '03:00 PM – 05:00 PM', title: 'Wellness, Anti-Ragging & Safety Briefing', speaker: 'Dr. Kavita Rao (Counselor)', venue: 'Aurora Auditorium (AUD-01)', tip: 'Save SOS numbers & learn night shuttle protocol.' },
];

export const FIRST_DAY_ESSENTIALS = [
  {
    id: 'attendance',
    title: 'Attendance & Leave Rules',
    badge: '75% Minimum',
    summary: 'You need at least 75% attendance per subject (lectures + labs separately) to sit for End-Semester Exams.',
    bullets: [
      'Medical condonation allows up to 10% waiver with Wellness Center certificate.',
      'Hackathon / Official Club Duty Leave must be pre-approved via ERP within 3 days.',
      'Biometric + faculty roll-call closes 10 minutes after class starts.',
    ],
  },
  {
    id: 'grading',
    title: 'Credit System & 10-Point Grading',
    badge: 'SGPA / CGPA',
    summary: 'Each semester carries 20–22 credits. Internal Assessments (40%) + End-Sem Exam (60%) decide your letter grade.',
    bullets: [
      'O (90–100%) = 10 pts • A+ (80–89%) = 9 pts • A (70–79%) = 8 pts • B+ (60–69%) = 7 pts.',
      'Minimum pass grade is P (40% overall and at least 35% in End-Sem).',
      'Labs & mini-projects carry 1.5–2 credits and boost SGPA quickly!',
    ],
  },
  {
    id: 'wifi',
    title: 'CampusNet-5G Wi-Fi & Dress Code',
    badge: 'Quick Setup',
    summary: 'Seamless campus Wi-Fi works across academic blocks, library, and hostels using your ERP credentials.',
    bullets: [
      "Connect to SSID 'CampusNet-5G' → Choose PEAP / MSCHAPv2 → Use your Roll No & ERP password.",
      'Dress code: Neat casuals for lectures; closed-toe shoes + lab coat mandatory in Chemistry/Mech/Hardware labs.',
      'Keep your Smart ID Card clipped visibly at all gates and exam halls.',
    ],
  },
];

export function getTimetableFor(branch, section) {
  const wingPrefix = { ECE: 'EC', MECH: 'ME', AI_DS: 'AI', CIVIL: 'CE' }[branch] || 'CS';
  const secNum = { B: '2', C: '3' }[section] || '1';
  return [
    { time: '09:00 – 09:55', startMin: 540, endMin: 595, subject: 'Engineering Mathematics I', room: `${wingPrefix}-${secNum}01`, faculty: 'Prof. R. Iyer', type: 'Lecture' },
    { time: '10:05 – 11:00', startMin: 605, endMin: 660, subject: 'Problem Solving & Programming', room: 'CS-101', faculty: 'Prof. S. Menon', type: 'Lecture' },
    { time: '11:15 – 12:10', startMin: 675, endMin: 730, subject: 'Digital Logic & Systems', room: `${wingPrefix}-${secNum}04`, faculty: 'Dr. K. Verma', type: 'Lecture' },
    { time: '12:10 – 01:15', startMin: 730, endMin: 795, subject: 'Lunch Break & Quad Hangout', room: 'Starlight Canteen', faculty: '—', type: 'Break' },
    { time: '01:15 – 03:10', startMin: 795, endMin: 910, subject: `${branch} Core Studio Lab (Batch ${section})`, room: `AI-401 / Lab ${secNum}`, faculty: 'Lab Mentor Priya', type: 'Lab' },
    { time: '03:20 – 04:15', startMin: 920, endMin: 975, subject: 'Communication & Design Thinking', room: 'CS-304', faculty: "Prof. A. D'Souza", type: 'Tutorial' },
  ];
}

export function findNextClassIndex(slots) {
  const now = new Date();
  const nowMin = now.getHours() * 60 + now.getMinutes();
  const idx = slots.findIndex((s) => s.type !== 'Break' && s.endMin > nowMin);
  return idx >= 0 ? idx : 0;
}

export const FACULTY_DIRECTORY = [
  { id: 'f1', name: 'Prof. Aarav Kulkarni', role: 'HOD, Computer Science', dept: 'CSE', cabin: 'CS-310', hours: 'Mon–Fri 2:00 – 4:00 PM', email: 'hod.cse@campus.edu' },
  { id: 'f2', name: 'Dr. Sneha Subramanian', role: 'First-Year Class Advisor (Sec A & B)', dept: 'CSE / AI_DS', cabin: 'CS-112', hours: 'Daily 12:15 – 1:15 PM', email: 'sneha.s@campus.edu' },
  { id: 'f3', name: 'Dr. Kiran Verma', role: 'Associate Prof, Digital Systems', dept: 'ECE', cabin: 'EC-208', hours: 'Tue & Thu 3:00 – 5:00 PM', email: 'kiran.v@campus.edu' },
  { id: 'f4', name: 'Prof. Meera Nair', role: 'Dean Academics & Grading Cell', dept: 'Admin / Exam Cell', cabin: 'EXM-105', hours: 'Mon–Fri 10:30 AM – 1:00 PM', email: 'dean.academics@campus.edu' },
  { id: 'f5', name: 'Priya Deshmukh', role: 'Senior Coding Lab Assistant', dept: 'CSE Labs', cabin: 'AI-401', hours: 'Mon–Sat 9:00 AM – 5:00 PM', email: 'lab.ai@campus.edu' },
  { id: 'f6', name: 'Dr. Vikram Joshi', role: 'HOD, Mechanical & Robotics', dept: 'MECH', cabin: 'ME-102', hours: 'Mon, Wed, Fri 2:30 – 4:30 PM', email: 'hod.mech@campus.edu' },
];

export const BUS_ROUTES = [
  { name: 'Route 1 • North Express', summary: 'Metro Hub → Tech Park → Campus Gate', status: 'On Time', morning: '7:35 AM', evening: '4:45 PM', stops: ['North Metro 7:35', 'Oakwood Circle 7:50', 'Tech Park 8:10', 'Campus Main Gate 8:35'] },
  { name: 'Route 2 • East Loop', summary: 'Riverview → City Mall → Campus Gate', status: 'Arriving 5m', morning: '7:40 AM', evening: '4:45 PM', stops: ['Riverview 7:40', 'City Mall 8:00', 'Lotus Square 8:20', 'Campus Main Gate 8:40'] },
  { name: 'Route 3 • South Express', summary: 'Greenhills → Railway Stn → Campus Gate', status: 'On Time', morning: '7:25 AM', evening: '5:15 PM', stops: ['Greenhills 7:25', 'Central Station 7:50', 'Botanical Gate 8:15', 'Campus Main Gate 8:40'] },
  { name: 'Campus Night Shuttle', summary: 'Library ↔ Maple/Cedar Hostels ↔ Main Gate', status: 'Every 15m', morning: '6:00 PM', evening: '10:15 PM', stops: ['Central Library', 'CS Atrium', 'Starlight Canteen', 'Maple & Cedar Hostels'] },
];

export const MEAL_MENUS = [
  { meal: 'Breakfast', time: '7:30 – 9:30 AM', canteen: ['Masala Dosa & Chutney', 'Avocado Toast', 'Iced Cold Brew'], mess: ['Idli Sambar & Medu Vada', 'Poha & Sev', 'Boiled Eggs / Sprouts', 'Filter Coffee & Milk'] },
  { meal: 'Lunch', time: '12:10 – 2:15 PM', canteen: ['Paneer Tikka Rice Bowl', 'Grilled Veg Panini', 'Mango Lassi'], mess: ['Jeera Rice & Dal Tadka', 'Aloo Gobi & Roti', 'Curd Rice & Pickle', 'Watermelon'] },
  { meal: 'Evening Snacks', time: '4:30 – 6:15 PM', canteen: ['Pani Puri Bar', 'Cheese Corn Momos', 'Masala Chai'], mess: ['Samosa & Mint Chutney', 'Banana Cake', 'Ginger Tea & Lemon Cooler'] },
  { meal: 'Dinner', time: '7:30 – 9:45 PM', canteen: ['Hakka Noodles', 'Peri-Peri Fries'], mess: ['Chapati & Veg Kofta', 'Steamed Rice & Rasam', 'Hot Gulab Jamun', 'Warm Milk'] },
];

export const ACADEMIC_CALENDAR = [
  { date: 'Jan 18 – 20', title: 'Internal Assessment 1 (IA-1)', type: 'EXAM', note: 'Syllabus: Units 1 & 2. Carry Smart ID Card.' },
  { date: 'Feb 14 – 16', title: 'Aurora Tech & Cultural Fest', type: 'FEST', note: '3 days of hackathons, battle of bands & food stalls!' },
  { date: 'Mar 04 – 09', title: 'Mid-Semester Spring Break', type: 'HOLIDAY', note: 'Hostel mess remains open on reduced schedule.' },
  { date: 'Mar 24 – 27', title: 'Internal Assessment 2 (IA-2)', type: 'EXAM', note: 'Covers Units 3 & 4 across all first-year sections.' },
  { date: 'Apr 15 – 22', title: 'Practical & Lab End-Sem Exams', type: 'LAB', note: 'Check batch slots posted outside CS-101 & AI-401.' },
  { date: 'May 02 – 16', title: 'End-Semester Theory Examinations', type: 'EXAM', note: 'Hall tickets unlock at 75% attendance on ERP.' },
];

export const CAMPUS_CLUBS = [
  { id: 'bytecraft', name: 'ByteCraft Coding Guild', category: 'Technical', lead: 'Rohan Bhatia (3rd Yr)', deadline: 'Recruiting till Jan 25', meeting: 'CS-304 • Wed 5 PM', desc: 'CP, Android, Web & weekend hackathons.', handle: '@bytecraft.campus' },
  { id: 'robospark', name: 'RoboSpark Makers', category: 'Technical', lead: 'Ananya Rao (3rd Yr)', deadline: 'Recruiting till Jan 28', meeting: 'EC-202 • Thu 5:15 PM', desc: 'Drones, ROS bots & line-follower arenas.', handle: '@robospark_lab' },
  { id: 'euphony', name: 'Euphony Music Collective', category: 'Cultural', lead: 'Zoya Khan (4th Yr)', deadline: 'Auditions Jan 22', meeting: 'AUD Foyer • Fri 5 PM', desc: 'Indie bands, acapella & open-mic nights.', handle: '@euphony.uni' },
  { id: 'shutterbug', name: 'ShutterBug Photo & Film', category: 'Cultural', lead: 'Devansh Patel (3rd Yr)', deadline: 'Portfolio till Jan 30', meeting: 'Quad Steps • Sat 4 PM', desc: 'Campus reels, darkroom prints & fest coverage.', handle: '@shutterbug.cam' },
  { id: 'trailblazers', name: 'Campus Athletics & Badminton', category: 'Sports', lead: 'Coach Tara Singh', deadline: 'Trials Mon–Fri 6 AM', meeting: 'Indoor Sports Arena', desc: 'Badminton, basketball, frisbee & morning runs.', handle: '@campus.sports' },
];

export const EMERGENCY_CONTACTS = [
  { id: 'sec_247', title: 'Campus Security Control (24/7)', subtitle: 'Main Gate & Night Patrol Dispatch', phone: '+9118001029911', hours: '24/7 Immediate', primary: true },
  { id: 'med_amb', title: 'Medical Room & Ambulance', subtitle: 'Wellness Center • Dr. On Call', phone: '+9118001029922', hours: '24/7 Duty Nurse', primary: true },
  { id: 'anti_rag', title: 'Anti-Ragging Helpline', subtitle: 'Zero-Tolerance National & Campus Cell', phone: '+9118001805522', hours: '24/7 Confidential', primary: true },
  { id: 'warden_boys', title: 'Cedar Hostel Warden (Mr. Sharma)', subtitle: 'Hostel emergencies & late entry', phone: '+919800011223', hours: '24/7 On-Campus', primary: false },
  { id: 'warden_girls', title: 'Maple Hostel Warden (Ms. Nair)', subtitle: 'Hostel emergencies & medical escort', phone: '+919800011224', hours: '24/7 On-Campus', primary: false },
  { id: 'counselor', title: 'Student Counseling & MindCare', subtitle: 'Free confidential mental health booking (Room MED-1F)', phone: '+919800011225', hours: 'Mon–Sat 9 AM – 7 PM', primary: false },
];

export const DEFAULT_ANNOUNCEMENTS = [
  {
    id: 'seed_1',
    title: 'Welcome Freshers! Induction Week Kickoff',
    body: 'Collect your Smart ID Card at LIB-02 and join the Welcome Session at Aurora Auditorium with your branch mentor.',
    category: 'EVENT',
    targetAudience: 'ALL',
    venue: 'Aurora Auditorium',
    eventTime: 'Today • 9:30 AM',
  },
  {
    id: 'seed_2',
    title: 'Hosteler Night Shuttle Extended to 10:15 PM',
    body: 'Extra shuttle loops between Central Library and Maple/Cedar Hostels during orientation & lab prep weeks.',
    category: 'BUS',
    targetAudience: 'HOSTELER',
    venue: 'Library ↔ Hostels',
    eventTime: 'Daily 6:00 – 10:15 PM',
  },
  {
    id: 'seed_3',
    title: 'Exam Cell ERP Verification Window Open',
    body: 'First-year students must verify spelling of their name and branch on ERP before IA-1 hall ticket generation.',
    category: 'EXAM',
    targetAudience: 'ALL',
    venue: 'EXM-105 / Student ERP',
    eventTime: 'Closes Jan 10',
  },
];

export const DEFAULT_LOST_FOUND = [
  {
    id: 'lf_1',
    status: 'FOUND',
    item: 'Pastel Lilac Hydroflask Bottle',
    location: 'Turing CS-304 back row',
    contact: 'CS Atrium Helpdesk',
    time: '2 hrs ago',
    photo: null,
  },
  {
    id: 'lf_2',
    status: 'LOST',
    item: 'Casio fx-991CW Scientific Calculator',
    location: 'Starlight Canteen Terrace',
    contact: 'Ask at Student Council desk',
    time: 'Yesterday',
    photo: null,
  },
];
