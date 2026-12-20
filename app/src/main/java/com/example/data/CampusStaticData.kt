package com.example.data

import com.example.model.AcademicEvent
import com.example.model.BusRouteInfo
import com.example.model.CampusAnnouncement
import com.example.model.CampusClub
import com.example.model.CampusMapPin
import com.example.model.ChecklistTemplate
import com.example.model.EmergencyContact
import com.example.model.FacultyMember
import com.example.model.FirstDayGuideTopic
import com.example.model.MapPinCategory
import com.example.model.MealMenu
import com.example.model.OrientationSession
import com.example.model.QrWaypoint
import com.example.model.RoomLocation
import com.example.model.TimetableSlot
import java.util.Calendar

object CampusStaticData {

    val mapPins = listOf(
        CampusMapPin(
            id = "cs_block",
            name = "Turing CS & AI Block",
            shortCode = "CS",
            category = MapPinCategory.ACADEMIC,
            mapX = 0.27f,
            mapY = 0.30f,
            hours = "7:30 AM – 8:00 PM",
            summary = "Computer Science, AI & Data Science classrooms, coding labs, and HOD cabins.",
            floors = listOf("G: Atrium & Helpdesk", "1F: Lecture Halls CS-101..108", "2F: Innovation Labs", "3F: CS-301..308 & AI Wing"),
            amenities = listOf("Elevator", "Restrooms", "Water Cooler", "Wi-Fi Zone")
        ),
        CampusMapPin(
            id = "ece_block",
            name = "Tesla ECE & Mech Hub",
            shortCode = "EC",
            category = MapPinCategory.LAB,
            mapX = 0.72f,
            mapY = 0.26f,
            hours = "8:00 AM – 7:00 PM",
            summary = "Robotics Lab, Embedded Systems, IoT Studio, and Mechanical CAD Workshop.",
            floors = listOf("G: Robotics & CAD", "1F: EC-101..106", "2F: VLSI & IoT Labs"),
            amenities = listOf("3D Printers", "Restrooms", "Locker Bays")
        ),
        CampusMapPin(
            id = "library",
            name = "Central Knowledge Library",
            shortCode = "LIB",
            category = MapPinCategory.ACADEMIC,
            mapX = 0.50f,
            mapY = 0.44f,
            hours = "8:00 AM – 11:00 PM",
            summary = "4-floor quiet study pods, textbook bank, e-journal kiosks, and ID card desk.",
            floors = listOf("G: Issue Counter & ID Desk", "1F: Silent Reading", "2F: Reference & IEEE Pods"),
            amenities = listOf("AC Study Pods", "Printing Kiosk", "Restrooms")
        ),
        CampusMapPin(
            id = "auditorium",
            name = "Aurora Main Auditorium",
            shortCode = "AUD",
            category = MapPinCategory.AUDITORIUM,
            mapX = 0.22f,
            mapY = 0.62f,
            hours = "8:00 AM – 9:30 PM",
            summary = "1,200-seat orientation auditorium, cultural stage, and induction welcome hall.",
            floors = listOf("G: Main Hall & Foyer", "1F: Balcony & AV Booth"),
            amenities = listOf("Restrooms", "Wheelchair Ramp", "Foyer Snacks")
        ),
        CampusMapPin(
            id = "canteen",
            name = "Starlight Canteen & Mess",
            shortCode = "FOOD",
            category = MapPinCategory.FOOD,
            mapX = 0.53f,
            mapY = 0.67f,
            hours = "7:00 AM – 10:30 PM",
            summary = "Fresh bowls, dosas, iced brew bar, and Hosteler Dining Hall on the upper terrace.",
            floors = listOf("G: Starlight Cafe & Food Court", "1F: Hosteler Mess Hall"),
            amenities = listOf("UPI Counters", "Veg & Jain Kitchen", "Drinking Water")
        ),
        CampusMapPin(
            id = "hostel",
            name = "Maple & Cedar Hostels",
            shortCode = "HST",
            category = MapPinCategory.HOSTEL,
            mapX = 0.80f,
            mapY = 0.58f,
            hours = "24/7 (Curfew 10:00 PM)",
            summary = "First-year Maple (Girls) & Cedar (Boys) wings with warden office & laundry room.",
            floors = listOf("G: Warden Office & Study Lounge", "1F–4F: Twin-sharing Rooms"),
            amenities = listOf("24/7 Guard", "Laundry", "Medical First-Aid")
        ),
        CampusMapPin(
            id = "admin_exam",
            name = "Admin, Exam Cell & ATM",
            shortCode = "ADM",
            category = MapPinCategory.AMENITY,
            mapX = 0.48f,
            mapY = 0.18f,
            hours = "9:00 AM – 5:30 PM (ATM 24/7)",
            summary = "Exam Cell (EXM-105), Fee Counter, Scholarship Desk, SBI/HDFC ATMs, and Main Gate Parking.",
            floors = listOf("G: Fee & ATM Plaza", "1F: Exam Cell EXM-105 & Registrar"),
            amenities = listOf("24/7 ATM", "Bike Parking", "Restrooms")
        ),
        CampusMapPin(
            id = "medical",
            name = "Wellness & Medical Room",
            shortCode = "MED",
            category = MapPinCategory.AMENITY,
            mapX = 0.75f,
            mapY = 0.82f,
            hours = "24/7 Duty Nurse • Doctor 9 AM–6 PM",
            summary = "Campus infirmary, 24/7 ambulance bay, and confidential student counseling suite.",
            floors = listOf("G: Triage & Ambulance Bay", "1F: Counseling Suite"),
            amenities = listOf("24/7 Ambulance", "Pharmacy Kit", "Counselor")
        )
    )

    val rooms = listOf(
        RoomLocation("CS-304", "Algorithms & Data Structures Hall", "Turing CS Block", "3rd Floor, East Wing", "Smart Lecture Room", "Take CS Lobby lift to 3F, turn right past the water fountain, 3rd door on left."),
        RoomLocation("CS-101", "First-Year Programming Studio", "Turing CS Block", "1st Floor, Atrium Side", "Lecture + Live Coding", "Climb main atrium stairs to 1F; CS-101 is directly facing the glass landing."),
        RoomLocation("AI-401", "Neural Sandbox & GPU Lab", "Turing CS Block", "4th Floor, North Wing", "Computer Lab", "Use North Stairwell or Lift B to 4F; swipe ID card at the glass lab door."),
        RoomLocation("EC-202", "Digital Circuits & IoT Lab", "Tesla ECE Hub", "2nd Floor, West Wing", "Hardware Lab", "Enter Tesla Hub front porch, take stairs to 2F, turn left toward soldering bay."),
        RoomLocation("ME-108", "Engineering Graphics & CAD Studio", "Tesla ECE Hub", "1st Floor, South Wing", "Drawing & CAD", "Ground lobby right corridor, climb 1 flight of stairs, second studio on right."),
        RoomLocation("LIB-02", "Fresher Textbook Bank & ID Counter", "Central Library", "Ground Floor", "Service Desk", "Walk through Library main revolving doors; desk is immediately to your left."),
        RoomLocation("AUD-01", "Aurora Induction Stage", "Main Auditorium", "Ground Floor", "Main Hall", "Enter via Aurora Plaza fountain arches; Doors A & B lead to front rows."),
        RoomLocation("EXM-105", "Controller of Examinations Cell", "Admin Block", "1st Floor", "Admin Office", "Above ATM plaza; climb marble staircase to 1F, Room 105 has the teal notice board."),
        RoomLocation("MED-01", "24/7 Infirmary & First Aid", "Wellness Center", "Ground Floor", "Medical Room", "Behind Starlight Canteen garden path, adjacent to the ambulance parking bay.")
    )

    val qrWaypoints = listOf(
        QrWaypoint(
            qrCode = "QR-CS-LOBBY",
            spotName = "Turing CS Block Ground Atrium",
            building = "Turing CS & AI Block",
            floor = "Ground Floor",
            nearbyStairs = "Central Glass Staircase & Lift A (10m ahead)",
            routes = mapOf(
                "CS-304" to "Take Lift A to 3rd Floor -> Turn Right -> Pass CS-301 -> CS-304 is 20 steps ahead on the left.",
                "CS-101" to "Climb Central Glass Staircase 1 flight -> CS-101 is straight ahead!",
                "AI-401" to "Take Lift A to 4th Floor -> Turn Left -> Glass door at the end of North Wing.",
                "EXM-105" to "Exit CS Atrium North Door -> Walk 90m past the Cherry Blossom Lawn -> Admin Block 1F.",
                "MED-01" to "Exit CS East Door -> Walk past Starlight Canteen -> Green Wellness sign on right (3 min walk)."
            )
        ),
        QrWaypoint(
            qrCode = "QR-LIB-ATRIUM",
            spotName = "Central Library Main Foyer",
            building = "Central Knowledge Library",
            floor = "Ground Floor",
            nearbyStairs = "Quiet Spiral Stairs (Left) & Service Lift (Right)",
            routes = mapOf(
                "LIB-02" to "You're right here! Look 10 steps left of the security gate for the Textbook Bank.",
                "CS-304" to "Exit Library West Gate -> Cross Quad fountain -> Enter Turing CS Block -> Lift A to 3F.",
                "EXM-105" to "Exit Library North Arch -> 60m straight to Admin Block -> Climb to 1st Floor.",
                "AUD-01" to "Exit Library South-West path -> 2 min walk past the oak tree circle."
            )
        ),
        QrWaypoint(
            qrCode = "QR-HOSTEL-GATE",
            spotName = "Maple & Cedar Hostel Main Arch",
            building = "Hostel Plaza",
            floor = "Ground Floor",
            nearbyStairs = "Covered Walkway toward Starlight Canteen",
            routes = mapOf(
                "CS-304" to "Take Covered Walkway past Canteen -> Cross Quad -> Turing CS Block Lift A to 3F (5 min walk).",
                "MED-01" to "Turn South at Hostel Gate -> 80m along garden lane to Wellness Center.",
                "EXM-105" to "Walk North behind Tesla Hub -> Admin Plaza 1F (6 min walk)."
            )
        ),
        QrWaypoint(
            qrCode = "QR-CANTEEN-PLAZA",
            spotName = "Starlight Canteen & Food Court",
            building = "Starlight Canteen",
            floor = "Ground Terrace",
            nearbyStairs = "Outer Terrace Stairs to Hosteler Mess (1F)",
            routes = mapOf(
                "CS-304" to "Walk North-West across Central Lawn -> Enter Turing CS Block -> 3F East Wing.",
                "AUD-01" to "Walk West along Cherry Blossom Avenue -> Aurora Auditorium is 2 mins away.",
                "MED-01" to "Head South-East behind Canteen -> Wellness & Medical Room is 90m ahead."
            )
        )
    )

    val checklistTemplates = listOf(
        ChecklistTemplate("id_card", "Collect Smart Student ID Card", "ADMISSION", "Required for library, lab entry & bus boarding.", "Library Ground Desk (LIB-02)"),
        ChecklistTemplate("fee_receipt", "Verify Semester Fee Receipt on ERP", "ADMISSION", "Download stamped PDF for scholarship & exam cell.", "Admin Ground Counter"),
        ChecklistTemplate("anti_ragging", "Submit Anti-Ragging Affidavit", "ADMISSION", "Upload UGC reference number to Student Portal.", "Student Affairs Desk"),
        ChecklistTemplate("campus_email", "Activate College Email & CampusNet Wi-Fi", "TECH", "Login with rollno@campus.edu for 5G Wi-Fi.", "IT Helpdesk, CS Atrium"),
        ChecklistTemplate("library_pass", "Activate Library & Book Bank Membership", "ACADEMIC", "Borrow up to 5 semester textbooks free.", "LIB-02 Counter"),
        ChecklistTemplate("erp_timetable", "Confirm Section Timetable & Biometric", "ACADEMIC", "Check your section lab batch & attendance sync.", "Department Coordinator"),
        ChecklistTemplate("hostel_biometric", "Hostel Warden Check-in & Mess Bio-Scan", "HOSTEL", "Register room key & curfew parent emergency number.", "Hostel Warden Office", hostelerOnly = true),
        ChecklistTemplate("bus_pass", "Collect Semester Bus Pass & Route Tag", "HOSTEL", "Choose pickup stop and sync live bus alerts.", "Transport Desk, Admin Block", dayScholarOnly = true)
    )

    val orientationSchedule = listOf(
        OrientationSession("Day 1 • Mon", "09:30 AM – 11:00 AM", "Vice-Chancellor Welcome & Campus Walk", "Dr. Meera Nair (Dean Academics)", "Aurora Auditorium (AUD-01)", "Carry admission offer letter & wear smart casuals."),
        OrientationSession("Day 1 • Mon", "02:00 PM – 04:00 PM", "Department Icebreaker & Mentor Pairing", "Prof. Aarav Kulkarni (HOD CSE)", "Turing CS-101 / Dept Halls", "Meet your senior buddy group & collect lab safety kit."),
        OrientationSession("Day 2 • Tue", "10:00 AM – 12:30 PM", "Credits, SGPA Grading & ERP Workshop", "Exam Cell Team", "Aurora Auditorium (AUD-01)", "Bring phone/laptop to activate ERP & CampusNet-5G."),
        OrientationSession("Day 3 • Wed", "11:00 AM – 01:30 PM", "Freshers' Club Fair & Cultural Jam", "Student Council & Club Leads", "Central Quad & Canteen Plaza", "Explore 18+ tech, music, robotics & sports clubs!"),
        OrientationSession("Day 4 • Thu", "03:00 PM – 05:00 PM", "Wellness, Anti-Ragging & Safety Briefing", "Dr. Kavita Rao (Counselor)", "Aurora Auditorium (AUD-01)", "Save SOS numbers & learn night shuttle protocol.")
    )

    val firstDayEssentials = listOf(
        FirstDayGuideTopic(
            id = "attendance",
            title = "Attendance & Leave Rules",
            badge = "75% Minimum",
            summary = "You need at least 75% attendance per subject (lectures + labs separately) to sit for End-Semester Exams.",
            bullets = listOf(
                "Medical condonation allows up to 10% waiver with Wellness Center certificate.",
                "Hackathon / Official Club Duty Leave must be pre-approved via ERP within 3 days.",
                "Biometric + faculty roll-call closes 10 minutes after class starts."
            )
        ),
        FirstDayGuideTopic(
            id = "grading",
            title = "Credit System & 10-Point Grading",
            badge = "SGPA / CGPA",
            summary = "Each semester carries 20–22 credits. Internal Assessments (40%) + End-Sem Exam (60%) decide your letter grade.",
            bullets = listOf(
                "O (90–100%) = 10 pts • A+ (80–89%) = 9 pts • A (70–79%) = 8 pts • B+ (60–69%) = 7 pts.",
                "Minimum pass grade is P (40% overall and at least 35% in End-Sem).",
                "Labs & mini-projects carry 1.5–2 credits and boost SGPA quickly!"
            )
        ),
        FirstDayGuideTopic(
            id = "wifi",
            title = "CampusNet-5G Wi-Fi & Dress Code",
            badge = "Quick Setup",
            summary = "Seamless campus Wi-Fi works across academic blocks, library, and hostels using your ERP credentials.",
            bullets = listOf(
                "Connect to SSID 'CampusNet-5G' -> Choose PEAP / MSCHAPv2 -> Use your Roll No & ERP password.",
                "Dress code: Neat casuals for lectures; closed-toe shoes + lab coat mandatory in Chemistry/Mech/Hardware labs.",
                "Keep your Smart ID Card clipped visibly at all gates and exam halls."
            )
        )
    )

    fun getTimetableFor(branch: String, section: String): List<TimetableSlot> {
        val wingPrefix = when (branch) {
            "ECE" -> "EC"
            "MECH" -> "ME"
            "AI_DS" -> "AI"
            "CIVIL" -> "CE"
            else -> "CS"
        }
        val secNum = when (section) {
            "B" -> "2"
            "C" -> "3"
            else -> "1"
        }
        return listOf(
            TimetableSlot("09:00 – 09:55", 9 * 60, 9 * 60 + 55, "Engineering Mathematics I", "$wingPrefix-${secNum}01", "Prof. R. Iyer", "Lecture"),
            TimetableSlot("10:05 – 11:00", 10 * 60 + 5, 11 * 60, "Problem Solving & Programming", "CS-101", "Prof. S. Menon", "Lecture"),
            TimetableSlot("11:15 – 12:10", 11 * 60 + 15, 12 * 60 + 10, "Digital Logic & Systems", "$wingPrefix-${secNum}04", "Dr. K. Verma", "Lecture"),
            TimetableSlot("12:10 – 01:15", 12 * 60 + 10, 13 * 60 + 15, "Lunch Break & Quad Hangout", "Starlight Canteen", "—", "Break"),
            TimetableSlot("01:15 – 03:10", 13 * 60 + 15, 15 * 60 + 10, "$branch Core Studio Lab (Batch $section)", "AI-401 / Lab $secNum", "Lab Mentor Priya", "Lab"),
            TimetableSlot("03:20 – 04:15", 15 * 60 + 20, 16 * 60 + 15, "Communication & Design Thinking", "CS-304", "Prof. A. D'Souza", "Tutorial")
        )
    }

    fun findNextClassIndex(slots: List<TimetableSlot>): Int {
        val cal = Calendar.getInstance()
        val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val idx = slots.indexOfFirst { it.slotType != "Break" && it.endMinutes > nowMinutes }
        return if (idx >= 0) idx else 0
    }

    val facultyDirectory = listOf(
        FacultyMember("f1", "Prof. Aarav Kulkarni", "HOD, Computer Science", "CSE", "CS-310", "Mon–Fri 2:00 – 4:00 PM", "hod.cse@campus.edu"),
        FacultyMember("f2", "Dr. Sneha Subramanian", "First-Year Class Advisor (Sec A & B)", "CSE / AI_DS", "CS-112", "Daily 12:15 – 1:15 PM", "sneha.s@campus.edu"),
        FacultyMember("f3", "Dr. Kiran Verma", "Associate Prof, Digital Systems", "ECE", "EC-208", "Tue & Thu 3:00 – 5:00 PM", "kiran.v@campus.edu"),
        FacultyMember("f4", "Prof. Meera Nair", "Dean Academics & Grading Cell", "Admin / Exam Cell", "EXM-105", "Mon–Fri 10:30 AM – 1:00 PM", "dean.academics@campus.edu"),
        FacultyMember("f5", "Priya Deshmukh", "Senior Coding Lab Assistant", "CSE Labs", "AI-401", "Mon–Sat 9:00 AM – 5:00 PM", "lab.ai@campus.edu"),
        FacultyMember("f6", "Dr. Vikram Joshi", "HOD, Mechanical & Robotics", "MECH", "ME-102", "Mon, Wed, Fri 2:30 – 4:30 PM", "hod.mech@campus.edu")
    )

    val busRoutes = listOf(
        BusRouteInfo("Route 1 • North Express", "Metro Hub -> Tech Park -> Campus Gate", "On Time", "7:35 AM", "4:45 PM", listOf("North Metro 7:35", "Oakwood Circle 7:50", "Tech Park 8:10", "Campus Main Gate 8:35")),
        BusRouteInfo("Route 2 • East Loop", "Riverview -> City Mall -> Campus Gate", "Arriving 5m", "7:40 AM", "4:45 PM", listOf("Riverview 7:40", "City Mall 8:00", "Lotus Square 8:20", "Campus Main Gate 8:40")),
        BusRouteInfo("Route 3 • South Express", "Greenhills -> Railway Stn -> Campus Gate", "On Time", "7:25 AM", "5:15 PM", listOf("Greenhills 7:25", "Central Station 7:50", "Botanical Gate 8:15", "Campus Main Gate 8:40")),
        BusRouteInfo("Campus Night Shuttle", "Library <-> Maple/Cedar Hostels <-> Main Gate", "Every 15m", "6:00 PM", "10:15 PM", listOf("Central Library", "CS Atrium", "Starlight Canteen", "Maple & Cedar Hostels"))
    )

    val mealMenus = listOf(
        MealMenu("Breakfast", "7:30 – 9:30 AM", listOf("Masala Dosa & Chutney", "Avocado Toast", "Iced Cold Brew"), listOf("Idli Sambar & Medu Vada", "Poha & Sev", "Boiled Eggs / Sprouts", "Filter Coffee & Milk")),
        MealMenu("Lunch", "12:10 – 2:15 PM", listOf("Paneer Tikka Rice Bowl", "Grilled Veg Panini", "Mango Lassi"), listOf("Jeera Rice & Dal Tadka", "Aloo Gobi & Roti", "Curd Rice & Pickle", "Watermelon")),
        MealMenu("Evening Snacks", "4:30 – 6:15 PM", listOf("Pani Puri Bar", "Cheese Corn Momos", "Masala Chai"), listOf("Samosa & Mint Chutney", "Banana Cake", "Ginger Tea & Lemon Cooler")),
        MealMenu("Dinner", "7:30 – 9:45 PM", listOf("Hakka Noodles", "Peri-Peri Fries"), listOf("Chapati & Veg Kofta", "Steamed Rice & Rasam", "Hot Gulab Jamun", "Warm Milk"))
    )

    val academicCalendar = listOf(
        AcademicEvent("Jan 18 – 20", "Internal Assessment 1 (IA-1)", "EXAM", "Syllabus: Units 1 & 2. Carry Smart ID Card."),
        AcademicEvent("Feb 14 – 16", "Aurora Tech & Cultural Fest", "FEST", "3 days of hackathons, battle of bands & food stalls!"),
        AcademicEvent("Mar 04 – 09", "Mid-Semester Spring Break", "HOLIDAY", "Hostel mess remains open on reduced schedule."),
        AcademicEvent("Mar 24 – 27", "Internal Assessment 2 (IA-2)", "EXAM", "Covers Units 3 & 4 across all first-year sections."),
        AcademicEvent("Apr 15 – 22", "Practical & Lab End-Sem Exams", "LAB", "Check batch slots posted outside CS-101 & AI-401."),
        AcademicEvent("May 02 – 16", "End-Semester Theory Examinations", "EXAM", "Hall tickets unlock at 75% attendance on ERP.")
    )

    val campusClubs = listOf(
        CampusClub("bytecraft", "ByteCraft Coding Guild", "Technical", "Rohan Bhatia (3rd Yr)", "Recruiting till Jan 25", "CS-304 • Wed 5 PM", "CP, Android, Web & weekend hackathons.", "@bytecraft.campus"),
        CampusClub("robospark", "RoboSpark Makers", "Technical", "Ananya Rao (3rd Yr)", "Recruiting till Jan 28", "EC-202 • Thu 5:15 PM", "Drones, ROS bots & line-follower arenas.", "@robospark_lab"),
        CampusClub("euphony", "Euphony Music Collective", "Cultural", "Zoya Khan (4th Yr)", "Auditions Jan 22", "AUD Foyer • Fri 5 PM", "Indie bands, acapella & open-mic nights.", "@euphony.uni"),
        CampusClub("shutterbug", "ShutterBug Photo & Film", "Cultural", "Devansh Patel (3rd Yr)", "Portfolio till Jan 30", "Quad Steps • Sat 4 PM", "Campus reels, darkroom prints & fest coverage.", "@shutterbug.cam"),
        CampusClub("trailblazers", "Campus Athletics & Badminton", "Sports", "Coach Tara Singh", "Trials Mon–Fri 6 AM", "Indoor Sports Arena", "Badminton, basketball, frisbee & morning runs.", "@campus.sports")
    )

    val emergencyContacts = listOf(
        EmergencyContact("sec_247", "Campus Security Control (24/7)", "Main Gate & Night Patrol Dispatch", "+9118001029911", "24/7 Immediate", isPrimarySos = true),
        EmergencyContact("med_amb", "Medical Room & Ambulance", "Wellness Center • Dr. On Call", "+9118001029922", "24/7 Duty Nurse", isPrimarySos = true),
        EmergencyContact("anti_rag", "Anti-Ragging Helpline", "Zero-Tolerance National & Campus Cell", "+9118001805522", "24/7 Confidential", isPrimarySos = true),
        EmergencyContact("warden_boys", "Cedar Hostel Warden (Mr. Sharma)", "Hostel emergencies & late entry", "+919800011223", "24/7 On-Campus"),
        EmergencyContact("warden_girls", "Maple Hostel Warden (Ms. Nair)", "Hostel emergencies & medical escort", "+919800011224", "24/7 On-Campus"),
        EmergencyContact("counselor", "Student Counseling & MindCare", "Free confidential mental health booking (Room MED-1F)", "+919800011225", "Mon–Sat 9 AM – 7 PM")
    )

    val defaultAnnouncements = listOf(
        CampusAnnouncement(
            id = "seed_1",
            authorId = "campus_admin",
            title = "Welcome Freshers! Induction Week Kickoff",
            body = "Collect your Smart ID Card at LIB-02 and join the Welcome Session at Aurora Auditorium with your branch mentor.",
            category = "EVENT",
            targetAudience = "ALL",
            visibility = "CAMPUS",
            venue = "Aurora Auditorium",
            eventTime = "Today • 9:30 AM"
        ),
        CampusAnnouncement(
            id = "seed_2",
            authorId = "campus_admin",
            title = "Hosteler Night Shuttle Extended to 10:15 PM",
            body = "Extra shuttle loops between Central Library and Maple/Cedar Hostels during orientation & lab prep weeks.",
            category = "BUS",
            targetAudience = "HOSTELER",
            visibility = "CAMPUS",
            venue = "Library <-> Hostels",
            eventTime = "Daily 6:00 – 10:15 PM"
        ),
        CampusAnnouncement(
            id = "seed_3",
            authorId = "campus_admin",
            title = "Exam Cell ERP Verification Window Open",
            body = "First-year students must verify spelling of their name and branch on ERP before IA-1 hall ticket generation.",
            category = "EXAM",
            targetAudience = "ALL",
            visibility = "CAMPUS",
            venue = "EXM-105 / Student ERP",
            eventTime = "Closes Jan 10"
        )
    )
}
