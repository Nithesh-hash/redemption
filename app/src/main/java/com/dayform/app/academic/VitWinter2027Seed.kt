package com.dayform.app.academic

import com.dayform.app.data.local.AcademicClassSlotEntity
import com.dayform.app.data.local.AcademicCourseEntity
import com.dayform.app.data.local.AcademicImportantDateEntity
import com.dayform.app.data.local.AcademicInternalItemEntity
import com.dayform.app.data.local.AcademicSemesterEntity
import com.dayform.app.data.local.AcademicSyllabusModuleEntity
import com.dayform.app.data.local.TimetableVersionEntity

object VitWinter2027Seed {

    fun defaultSemester() = AcademicSemesterEntity(
        id = 1L,
        name = "Winter Semester 2026-27",
        startDate = "2026-12-02",
        endDate = "2027-04-30",
        isActive = true
    )

    fun defaultVersion(semesterId: Long = 1L) = TimetableVersionEntity(
        id = 1L,
        semesterId = semesterId,
        name = "24MIS0319 Timetable",
        isActive = true
    )

    fun defaultClassSlots(semesterId: Long = 1L, versionId: Long = 1L): List<AcademicClassSlotEntity> = listOf(
        // MONDAY
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE206L", courseTitle = "Web Technologies (TH)", slotCode = "A1", roomNumber = "SJT823", dayOfWeek = 1, startTime = "08:00", endTime = "08:50", colorKey = "cobalt"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISTS202P", courseTitle = "Quantitative Skills Practice II (SS)", slotCode = "F1", roomNumber = "SJT125", dayOfWeek = 1, startTime = "09:00", endTime = "09:50", colorKey = "teal"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE407L", courseTitle = "UI & UX Design (TH)", slotCode = "D1", roomNumber = "SJT104", dayOfWeek = 1, startTime = "10:00", endTime = "10:50", colorKey = "burgundy"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE404L", courseTitle = "Design Patterns (TH)", slotCode = "TB1", roomNumber = "SJTG08", dayOfWeek = 1, startTime = "11:00", endTime = "11:50", colorKey = "forest"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE401L", courseTitle = "Embedded Systems and IoT (TH)", slotCode = "TG1", roomNumber = "SJT202", dayOfWeek = 1, startTime = "12:00", endTime = "12:50", colorKey = "orange"),
        // TUESDAY
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE404L", courseTitle = "Design Patterns (TH)", slotCode = "B1", roomNumber = "SJTG08", dayOfWeek = 2, startTime = "08:00", endTime = "08:50", colorKey = "forest"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE401L", courseTitle = "Embedded Systems and IoT (TH)", slotCode = "G1", roomNumber = "SJT202", dayOfWeek = 2, startTime = "09:00", endTime = "09:50", colorKey = "orange"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE308L", courseTitle = "Soft Computing (TH)", slotCode = "E1", roomNumber = "SJT125", dayOfWeek = 2, startTime = "10:00", endTime = "10:50", colorKey = "lavender"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE405L", courseTitle = "Network and Information Security (TH)", slotCode = "TC1", roomNumber = "SJT208", dayOfWeek = 2, startTime = "11:00", endTime = "11:50", colorKey = "mustard"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE401P", courseTitle = "Embedded Systems and IoT Lab (LO)", slotCode = "L41+L42", roomNumber = "SJT212", dayOfWeek = 2, startTime = "17:40", endTime = "19:20", colorKey = "orange"),
        // WEDNESDAY
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE405L", courseTitle = "Network and Information Security (TH)", slotCode = "C1", roomNumber = "SJT208", dayOfWeek = 3, startTime = "08:00", endTime = "08:50", colorKey = "mustard"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE206L", courseTitle = "Web Technologies (TH)", slotCode = "A1", roomNumber = "SJT823", dayOfWeek = 3, startTime = "09:00", endTime = "09:50", colorKey = "cobalt"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISTS202P", courseTitle = "Quantitative Skills Practice II (SS)", slotCode = "F1", roomNumber = "SJT125", dayOfWeek = 3, startTime = "10:00", endTime = "10:50", colorKey = "teal"),
        // THURSDAY
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE407L", courseTitle = "UI & UX Design (TH)", slotCode = "D1", roomNumber = "SJT104", dayOfWeek = 4, startTime = "08:00", endTime = "08:50", colorKey = "burgundy"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE404L", courseTitle = "Design Patterns (TH)", slotCode = "B1", roomNumber = "SJTG08", dayOfWeek = 4, startTime = "09:00", endTime = "09:50", colorKey = "forest"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE401L", courseTitle = "Embedded Systems and IoT (TH)", slotCode = "G1", roomNumber = "SJT202", dayOfWeek = 4, startTime = "10:00", endTime = "10:50", colorKey = "orange"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE308L", courseTitle = "Soft Computing (TH)", slotCode = "TE1", roomNumber = "SJT125", dayOfWeek = 4, startTime = "11:00", endTime = "11:50", colorKey = "lavender"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE206P", courseTitle = "Web Technologies Lab (LO)", slotCode = "L53+L54", roomNumber = "SJTG17", dayOfWeek = 4, startTime = "17:40", endTime = "19:20", colorKey = "cobalt"),
        // FRIDAY
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE308L", courseTitle = "Soft Computing (TH)", slotCode = "E1", roomNumber = "SJT125", dayOfWeek = 5, startTime = "08:00", endTime = "08:50", colorKey = "lavender"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE405L", courseTitle = "Network and Information Security (TH)", slotCode = "C1", roomNumber = "SJT208", dayOfWeek = 5, startTime = "09:00", endTime = "09:50", colorKey = "mustard"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE206L", courseTitle = "Web Technologies (TH)", slotCode = "TA1", roomNumber = "SJT823", dayOfWeek = 5, startTime = "10:00", endTime = "10:50", colorKey = "cobalt"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISTS202P", courseTitle = "Quantitative Skills Practice II (SS)", slotCode = "TF1", roomNumber = "SJT125", dayOfWeek = 5, startTime = "11:00", endTime = "11:50", colorKey = "teal"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE407L", courseTitle = "UI & UX Design (TH)", slotCode = "TD1", roomNumber = "SJT104", dayOfWeek = 5, startTime = "12:00", endTime = "12:50", colorKey = "burgundy"),
        AcademicClassSlotEntity(semesterId = semesterId, versionId = versionId, courseCode = "ISWE407P", courseTitle = "UI & UX Design Lab (LO)", slotCode = "L57+L58", roomNumber = "SJT217", dayOfWeek = 5, startTime = "15:51", endTime = "17:30", colorKey = "burgundy")
    )

    val IMPORTANT_DATES = listOf(
        AcademicImportantDateEntity(dateLabel = "05.10.2026 & 06.10.2026", startDateIso = "2026-10-05", endDateIso = "2026-10-06", title = "Course wish list registration by students", tag = "Registration", sortOrder = 1),
        AcademicImportantDateEntity(dateLabel = "28.10.2026 (Wed)", startDateIso = "2026-10-28", endDateIso = "2026-10-28", title = "Mock - Course registration for Freshers", tag = "Registration", sortOrder = 2),
        AcademicImportantDateEntity(dateLabel = "01.11.2026 (Sun)", startDateIso = "2026-11-01", endDateIso = "2026-11-01", title = "Course registration by students", tag = "Registration", sortOrder = 3),
        AcademicImportantDateEntity(dateLabel = "02.12.2026 (Wed)", startDateIso = "2026-12-02", endDateIso = "2026-12-02", title = "Commencement of Winter Semester 2026-27", tag = "Academic", sortOrder = 4),
        AcademicImportantDateEntity(dateLabel = "02.12.2026 – 04.12.2026", startDateIso = "2026-12-02", endDateIso = "2026-12-04", title = "Course add/drop option for students", tag = "Registration", sortOrder = 5),
        AcademicImportantDateEntity(dateLabel = "11.12.2026 (Fri)", startDateIso = "2026-12-11", endDateIso = "2026-12-11", title = "Last date for the payment of re-registration fees", tag = "Academic", sortOrder = 6),
        AcademicImportantDateEntity(dateLabel = "20.12.2026 – 03.01.2027", startDateIso = "2026-12-20", endDateIso = "2027-01-03", title = "Winter Vacation for the students (15 Days)", tag = "Holiday", sortOrder = 7),
        AcademicImportantDateEntity(dateLabel = "15.01.2027 – 17.01.2027", startDateIso = "2027-01-15", endDateIso = "2027-01-17", title = "Pongal Holidays", tag = "Holiday", sortOrder = 8),
        AcademicImportantDateEntity(dateLabel = "24.01.2027 – 31.01.2027", startDateIso = "2027-01-24", endDateIso = "2027-01-31", title = "Continuous Assessment Test - I", tag = "Exam", sortOrder = 9),
        AcademicImportantDateEntity(dateLabel = "26.01.2027 (Tue)", startDateIso = "2027-01-26", endDateIso = "2027-01-26", title = "Republic Day (Holiday)", tag = "Holiday", sortOrder = 10),
        AcademicImportantDateEntity(dateLabel = "11.02.2027 – 14.02.2027", startDateIso = "2027-02-11", endDateIso = "2027-02-14", title = "Riviera 2027", tag = "Event", sortOrder = 11),
        AcademicImportantDateEntity(dateLabel = "22.02.2027 – 24.02.2027", startDateIso = "2027-02-22", endDateIso = "2027-02-24", title = "Course withdrawal option for students", tag = "Academic", sortOrder = 12),
        AcademicImportantDateEntity(dateLabel = "07.03.2027 – 14.03.2027", startDateIso = "2027-03-07", endDateIso = "2027-03-14", title = "Continuous Assessment Test - II", tag = "Exam", sortOrder = 13),
        AcademicImportantDateEntity(dateLabel = "10.03.2027 (Wed)", startDateIso = "2027-03-10", endDateIso = "2027-03-10", title = "Ramzan", tag = "Holiday", sortOrder = 14),
        AcademicImportantDateEntity(dateLabel = "22.03.2027 (Mon)", startDateIso = "2027-03-22", endDateIso = "2027-03-22", title = "Holi (Holiday)", tag = "Holiday", sortOrder = 15),
        AcademicImportantDateEntity(dateLabel = "26.03.2027 (Fri)", startDateIso = "2027-03-26", endDateIso = "2027-03-26", title = "Good Friday (No Instructional Day)", tag = "Holiday", sortOrder = 16),
        AcademicImportantDateEntity(dateLabel = "08.04.2027 (Thu)", startDateIso = "2027-04-08", endDateIso = "2027-04-08", title = "Telugu New Year's Day (No Instructional Day)", tag = "Holiday", sortOrder = 17),
        AcademicImportantDateEntity(dateLabel = "14.04.2027 (Wed)", startDateIso = "2027-04-14", endDateIso = "2027-04-14", title = "Tamil New Year's Day / Dr. B. R. Ambedkar Birthday (Holiday)", tag = "Holiday", sortOrder = 18),
        AcademicImportantDateEntity(dateLabel = "16.04.2027 (Fri)", startDateIso = "2027-04-16", endDateIso = "2027-04-16", title = "Last instructional day for theory classes", tag = "Academic", sortOrder = 19),
        AcademicImportantDateEntity(dateLabel = "19.04.2027 (Mon)", startDateIso = "2027-04-19", endDateIso = "2027-04-19", title = "Commencement of final assessment test (FAT) for theory courses", tag = "Exam", sortOrder = 20),
        AcademicImportantDateEntity(dateLabel = "10.05.2027 (Mon)", startDateIso = "2027-05-10", endDateIso = "2027-05-10", title = "Commencement of Summer Term 2026-27 (Tentative)", tag = "Academic", sortOrder = 21),
        AcademicImportantDateEntity(dateLabel = "05.07.2027 (Mon)", startDateIso = "2027-07-05", endDateIso = "2027-07-05", title = "Commencement of Fall Semester 2027-28 (Tentative)", tag = "Academic", sortOrder = 22)
    )

    val COURSES = listOf(
        AcademicCourseEntity(courseCode = "ICHY102N", courseTitle = "Environmental Sciences", courseType = "Online Course", credits = "2.0", category = "Non-graded Core Requirement", courseOption = "Regular", classId = "VL2026270506055", slotVenue = "NIL - NIL", faculty = "SRINIVASAN LATHA - SAS", colorKey = "forest"),
        AcademicCourseEntity(courseCode = "ISTS202P", courseTitle = "Quantitative Skills Practice II", courseType = "Soft Skill", credits = "1.5", category = "Foundation Core", courseOption = "Regular", classId = "VL2026270500103", slotVenue = "F1+TF1 - SJT125", faculty = "FACE (APT) - SSL", colorKey = "teal"),
        AcademicCourseEntity(courseCode = "ISWE206L", courseTitle = "Web Technologies", courseType = "Theory Only", credits = "3.0", category = "Discipline Core", courseOption = "Regular", classId = "VL2026270503523", slotVenue = "A1+TA1 - SJT823", faculty = "PORKODI S - SCORE", colorKey = "cobalt"),
        AcademicCourseEntity(courseCode = "ISWE206P", courseTitle = "Web Technologies Lab", courseType = "Lab Only", credits = "1.0", category = "Discipline Core", courseOption = "Regular", classId = "VL2026270503535", slotVenue = "L53+L54 - SJTG17", faculty = "PORKODI S - SCORE", colorKey = "cobalt"),
        AcademicCourseEntity(courseCode = "ISWE308L", courseTitle = "Soft Computing", courseType = "Theory Only", credits = "3.0", category = "Discipline Elective", courseOption = "Regular", classId = "VL2026270505988", slotVenue = "E1+TE1 - SJT125", faculty = "PRABUKUMAR M - SCORE", colorKey = "lavender"),
        AcademicCourseEntity(courseCode = "ISWE401L", courseTitle = "Embedded Systems and IoT", courseType = "Theory Only", credits = "3.0", category = "Discipline-linked Engineering Sciences", courseOption = "Regular", classId = "VL2026270503596", slotVenue = "G1+TG1 - SJT202", faculty = "NITHYA.S - SCORE", colorKey = "orange"),
        AcademicCourseEntity(courseCode = "ISWE401P", courseTitle = "Embedded Systems and IoT Lab", courseType = "Lab Only", credits = "1.0", category = "Discipline-linked Engineering Sciences", courseOption = "Regular", classId = "VL2026270503608", slotVenue = "L41+L42 - SJT212", faculty = "NITHYA.S - SCORE", colorKey = "orange"),
        AcademicCourseEntity(courseCode = "ISWE404L", courseTitle = "Design Patterns", courseType = "Theory Only", credits = "3.0", category = "Discipline Core", courseOption = "Regular", classId = "VL2026270503613", slotVenue = "B1+TB1 - SJTG08", faculty = "SENTHIL KUMARAN U - SCORE", colorKey = "forest"),
        AcademicCourseEntity(courseCode = "ISWE405L", courseTitle = "Network and Information Security", courseType = "Theory Only", credits = "3.0", category = "Discipline Core", courseOption = "Regular", classId = "VL2026270503636", slotVenue = "C1+TC1 - SJT208", faculty = "GUNDALA SWATHI - SCORE", colorKey = "mustard"),
        AcademicCourseEntity(courseCode = "ISWE407L", courseTitle = "User Interface and User Experience Design", courseType = "Theory Only", credits = "3.0", category = "Discipline Core", courseOption = "Regular", classId = "VL2026270503644", slotVenue = "D1+TD1 - SJT104", faculty = "SANTHOSH KUMAR S V N - SCORE", colorKey = "burgundy"),
        AcademicCourseEntity(courseCode = "ISWE407P", courseTitle = "User Interface and User Experience Design Lab", courseType = "Lab Only", credits = "1.0", category = "Discipline Core", courseOption = "Regular", classId = "VL2026270503653", slotVenue = "L57+L58 - SJT217", faculty = "SANTHOSH KUMAR S V N - SCORE", colorKey = "burgundy")
    )

    val SYLLABUS_MODULES = listOf(
        // ISWE206L
        AcademicSyllabusModuleEntity(courseCode = "ISWE206L", moduleTitle = "Module 1 – Introduction to HTML5 and CSS", topicsText = "HTML5 Basics; Audio and Video, Geolocation and GPS Service; Local Storage – Forms; CSS Importing, IDs, Classes, Selectors, Cascade, div/span, Typography, Colors; Positioning, Pseudo Classes, Box Model, CSS3, Attribute Selectors, Box Sizing, Shadows, Multi-column Layout, Opacity, Web Fonts, Transformations and Transitions", sortOrder = 1),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206L", moduleTitle = "Module 2 – Exploring JavaScript", topicsText = "JavaScript Basics, Variables, Operators, Variable Typing; Functions, Global & Local Variables; Document Object Model (DOM); Expressions and Control Flow, Conditional & Looping, Explicit Casting, Objects and Arrays; Regular Expression; Form Validation", sortOrder = 2),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206L", moduleTitle = "Module 3 – Introduction to jQuery", topicsText = "jQuery Basics, Selectors, Special Effects, Events, Manipulating the DOM; Applying CSS, DOM Traversals, Using jQuery Without Selectors; JSON; AJAX", sortOrder = 3),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206L", moduleTitle = "Module 4 – Introduction to PHP", topicsText = "Structure of PHP, Variables, Operators, Constants, Predefined Constants; Functions, Variable Scope, Control Flow, Casting, Dynamic Linking; Objects, Arrays, Date and Time Functions; File Handling, Form Handling, Regex, Validation and Error Handling", sortOrder = 4),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206L", moduleTitle = "Module 5 – Advanced PHP", topicsText = "File Uploading; File Handling; Cookies; Session Authentication; Graphics, Embedding Images, Drawing Images, Scaling Images, Color Handling", sortOrder = 5),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206L", moduleTitle = "Module 6 – PHP with MySQL, Mail Function", topicsText = "MySQL Basics; Command Line Access, Indexes, MySQL Functions, phpMyAdmin; Connecting MySQL Database, Querying MySQL with PHP; Practical MySQL, Form Handling with MySQL", sortOrder = 6),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206L", moduleTitle = "Module 7 – Introduction to Web 3.0", topicsText = "Introduction to Web 3.0, Web Evolution; Web 1.0 vs Web 2.0 vs Web 3.0; Need for Web 3.0; Layers of Web 3.0 Architecture; Real-world Examples, Applications, Business Benefits", sortOrder = 7),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206L", moduleTitle = "Module 8 – Contemporary Issues", topicsText = "Guest Lecture by Industrial Expert", sortOrder = 8),
        // ISWE206P
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 1 – HTML5 and CSS", topicsText = "Formatting Text Using HTML", sortOrder = 1),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 2 – HTML5 and CSS", topicsText = "HTML5 and CSS Layout", sortOrder = 2),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 3 – HTML5 and CSS", topicsText = "HTML Form and Table", sortOrder = 3),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 4 – JavaScript", topicsText = "JavaScript DOM", sortOrder = 4),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 5 – JavaScript", topicsText = "JavaScript Form Validation", sortOrder = 5),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 6 – jQuery", topicsText = "jQuery Selector and Event Manipulation", sortOrder = 6),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 7 – jQuery", topicsText = "jQuery DOM Manipulation", sortOrder = 7),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 8 – jQuery", topicsText = "jQuery AJAX JSON", sortOrder = 8),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 9 – PHP", topicsText = "PHP Basics, Function and Dynamic Linkage", sortOrder = 9),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 10 – PHP", topicsText = "PHP File Handling", sortOrder = 10),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 11 – Advanced PHP", topicsText = "PHP Cookie and Session", sortOrder = 11),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 12 – Advanced PHP", topicsText = "PHP Mail Function and Graphics", sortOrder = 12),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 13 – PHP MySQL", topicsText = "PHP MySQL Connectivity", sortOrder = 13),
        AcademicSyllabusModuleEntity(courseCode = "ISWE206P", moduleTitle = "Module 14 – PHP MySQL", topicsText = "PHP CRUD Using Form", sortOrder = 14),
        // ISWE404L
        AcademicSyllabusModuleEntity(courseCode = "ISWE404L", moduleTitle = "Module 1 – Introduction to Design Patterns", topicsText = "Introduction to Patterns, Pattern Categories, Relationship, Description, Architectural Patterns, MVC, Describing Design Patterns, Problem Solving", sortOrder = 1),
        AcademicSyllabusModuleEntity(courseCode = "ISWE404L", moduleTitle = "Module 2 – Creational Patterns", topicsText = "Need for Creational Patterns, Abstract Factory, Builder, Factory Methods, Prototype, Singleton", sortOrder = 2),
        AcademicSyllabusModuleEntity(courseCode = "ISWE404L", moduleTitle = "Module 3 – Structural Patterns – I", topicsText = "Need for Structural Patterns, Case Study, Adapter, Bridge, Composite, Decorator, Real-world Examples", sortOrder = 3),
        AcademicSyllabusModuleEntity(courseCode = "ISWE404L", moduleTitle = "Module 4 – Structural Patterns – II", topicsText = "Facade, Flyweight, Proxy, Real-world Examples, Comparative Analysis", sortOrder = 4),
        AcademicSyllabusModuleEntity(courseCode = "ISWE404L", moduleTitle = "Module 5 – Behavioral Patterns – I", topicsText = "Need for Behavioral Patterns, Chain of Responsibility, Command, Interpreter, Iterator, Mediator", sortOrder = 5),
        AcademicSyllabusModuleEntity(courseCode = "ISWE404L", moduleTitle = "Module 6 – Behavioral Patterns – II", topicsText = "Memento, Observer, State, Strategy, Template Method, Visitor, Comparative Analysis", sortOrder = 6),
        AcademicSyllabusModuleEntity(courseCode = "ISWE404L", moduleTitle = "Module 7 – Future Applications of Design Patterns", topicsText = "Design Vocabulary, Documentation, Refactoring, Design Alternatives, Real-time Case Studies", sortOrder = 7),
        AcademicSyllabusModuleEntity(courseCode = "ISWE404L", moduleTitle = "Module 8 – Contemporary Issues", topicsText = "Guest Lecture by Industry Experts – R&D Organizations", sortOrder = 8),
        // ISWE405L
        AcademicSyllabusModuleEntity(courseCode = "ISWE405L", moduleTitle = "Module 1 – Network Security Principles & Cryptographic Techniques", topicsText = "Computer Security Concepts, OSI Security Architecture, Network Security Model, Classical Encryption, Substitution & Transposition Ciphers, Rotor Machines, Affine Cipher", sortOrder = 1),
        AcademicSyllabusModuleEntity(courseCode = "ISWE405L", moduleTitle = "Module 2 – Private Key Cryptosystem", topicsText = "Block Cipher Structure, DES, Strength of DES, Block Cipher Design Principles, AES Structure & Transformation, Triple DES", sortOrder = 2),
        AcademicSyllabusModuleEntity(courseCode = "ISWE405L", moduleTitle = "Module 3 – Number Theory & Public Key Cryptosystem", topicsText = "Euclidean Algorithm, Modular Arithmetic, Prime Numbers, Fermat & Euler Theorems, RSA Algorithm, Elliptic Curve Cryptography, Diffie-Hellman Key Exchange", sortOrder = 3),
        AcademicSyllabusModuleEntity(courseCode = "ISWE405L", moduleTitle = "Module 4 – Cryptographic Hash Functions and MAC", topicsText = "Applications & Security of Hash Functions, CBC Hash Functions, SHA-512, Message Authentication Functions, MAC Security, HMAC, Key Wrapping", sortOrder = 4),
        AcademicSyllabusModuleEntity(courseCode = "ISWE405L", moduleTitle = "Module 5 – Key Distribution and User Authentication", topicsText = "Symmetric & Asymmetric Key Distribution, Remote User Authentication, Kerberos, Federated Identity Management", sortOrder = 5),
        AcademicSyllabusModuleEntity(courseCode = "ISWE405L", moduleTitle = "Module 6 – Web Security", topicsText = "Web Security, SSL, TLS, HTTPS, Electronic Mail Security, PGP, S/MIME", sortOrder = 6),
        AcademicSyllabusModuleEntity(courseCode = "ISWE405L", moduleTitle = "Module 7 – IP Security and Wireless Security", topicsText = "IEEE 802.11 Wireless LAN & 802.11i Security, WAP & WTLS, IP Security Policy, ESP, Security Associations & IKE", sortOrder = 7),
        AcademicSyllabusModuleEntity(courseCode = "ISWE405L", moduleTitle = "Module 8 – Contemporary Issues", topicsText = "Contemporary Security Issues", sortOrder = 8),
        // ISWE407L
        AcademicSyllabusModuleEntity(courseCode = "ISWE407L", moduleTitle = "Module 1 – Introduction to Interaction Design", topicsText = "Good and Poor Design, Interaction Design, UX, Understanding Users, Accessibility & Inclusiveness, Usability Goals, UX Goals, Process of Interaction Design", sortOrder = 1),
        AcademicSyllabusModuleEntity(courseCode = "ISWE407L", moduleTitle = "Module 2 – UI Design and Conceptualization", topicsText = "UI Design Tools, Design Process, Conceptualizing Interaction, Conceptual Models, Interface Metaphors, Interaction Types, Paradigms, Models & Frameworks", sortOrder = 2),
        AcademicSyllabusModuleEntity(courseCode = "ISWE407L", moduleTitle = "Module 3 – Cognitive Aspects", topicsText = "Attention, Perception, Memory, Learning, Reading/Speaking/Listening, Problem Solving, Mental Models, Gulfs of Execution & Evaluation, Distributed & Embodied Cognition", sortOrder = 3),
        AcademicSyllabusModuleEntity(courseCode = "ISWE407L", moduleTitle = "Module 4 – User and UX Research", topicsText = "Discover, Explore, Test & Listening Stages, User Research Steps & Benefits, User Interviews, User Personas", sortOrder = 4),
        AcademicSyllabusModuleEntity(courseCode = "ISWE407L", moduleTitle = "Module 5 – User Experience Design", topicsText = "Prototyping Types & Compromises, Conceptual & Physical Design, Prototyping & Wireframe Tools, Participatory Design", sortOrder = 5),
        AcademicSyllabusModuleEntity(courseCode = "ISWE407L", moduleTitle = "Module 6 – User Experience Testing", topicsText = "Evaluation Paradigms, Usability Testing, Experiments, Heuristic Evaluation, Walkthrough, Accessibility Testing, Analytics, A/B Testing, Fitts's Law, Predictive Models", sortOrder = 6),
        AcademicSyllabusModuleEntity(courseCode = "ISWE407L", moduleTitle = "Module 7 – UI Implementation and Handover", topicsText = "Handover Design Tools, Post-launching UX, User Feedback, Conversion Funnels, UX Metrics (CSAT, NPS, SUS, TPI)", sortOrder = 7),
        AcademicSyllabusModuleEntity(courseCode = "ISWE407L", moduleTitle = "Module 8 – Contemporary Issues", topicsText = "Contemporary Issues in UI/UX", sortOrder = 8),
        // ISWE308L
        AcademicSyllabusModuleEntity(courseCode = "ISWE308L", moduleTitle = "Module 1 – ANN: Supervised Learning Networks", topicsText = "Soft Computing Intro, ANN Evolution, Terminologies, Activation Functions, McCulloch-Pitts, Hebb, Perceptron, Adaline, Madaline, Back Propagation, RBF Network", sortOrder = 1),
        AcademicSyllabusModuleEntity(courseCode = "ISWE308L", moduleTitle = "Module 2 – Associative Memory Networks", topicsText = "Pattern Association, Auto & Hetero Associative Models, BAM, Hopfield Network, Iterative Auto Associative Memory (LAM)", sortOrder = 2),
        AcademicSyllabusModuleEntity(courseCode = "ISWE308L", moduleTitle = "Module 3 – Unsupervised Learning Networks", topicsText = "Fixed Weight Competitive Nets, Maxnet, Mexican Hat Net, Kohonen SOM, LVQ, Adaptive Resonance Theory (ART)", sortOrder = 3),
        AcademicSyllabusModuleEntity(courseCode = "ISWE308L", moduleTitle = "Module 4 – Fuzzy Sets and Fuzzy Relations", topicsText = "Fuzzy Sets, Fuzzy Operations, Fuzzy Relations, Membership Functions, Fuzzification & Defuzzification Methods", sortOrder = 4),
        AcademicSyllabusModuleEntity(courseCode = "ISWE308L", moduleTitle = "Module 5 – Fuzzy Logic and Approximate Reasoning", topicsText = "Fuzzy Truth Values, Propositions, Fuzzy Rules, Decomposition & Aggregation, Fuzzy Reasoning, Fuzzy Inference Systems", sortOrder = 5),
        AcademicSyllabusModuleEntity(courseCode = "ISWE308L", moduleTitle = "Module 6 – Fuzzy Decision Making and Logic Systems", topicsText = "Individual, Multi-objective, Multi-attribute Decision Making, Fuzzy Bayesian Decision Making", sortOrder = 6),
        AcademicSyllabusModuleEntity(courseCode = "ISWE308L", moduleTitle = "Module 7 – Genetic Algorithm & Hybrid Soft Computing", topicsText = "Genetic Modeling, Encoding, Selection, Crossover, Mutation, Search & Optimization, Convergence Theory, Neuro-Fuzzy & Genetic-Fuzzy Systems", sortOrder = 7),
        AcademicSyllabusModuleEntity(courseCode = "ISWE308L", moduleTitle = "Module 8 – Contemporary Issues", topicsText = "Expert Talk from Industry & R&D Institution", sortOrder = 8),
        // ISWE401L
        AcademicSyllabusModuleEntity(courseCode = "ISWE401L", moduleTitle = "Module 1 – Introduction to Embedded Systems", topicsText = "Definition, Characteristics, Embedded vs General Computing, Classification, Core, Microprocessors, Microcontrollers, DSPs, ASICs, PLDs, COTS, Applications", sortOrder = 1),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401L", moduleTitle = "Module 2 – 8-bit Microcontroller (8051) Design", topicsText = "Controller Selection, 8051 Architecture, Addressing Modes, Instruction Set, Embedded Firmware & Embedded C Programming", sortOrder = 2),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401L", moduleTitle = "Module 3 – RTOS-Based Embedded System Design", topicsText = "OS Basics, Types of OS, Tasks, Processes & Threads, Multitasking, Task Scheduling, Communication, Drivers, Washing Machine & Automotive Examples", sortOrder = 3),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401L", moduleTitle = "Module 4 – IoT Network Architecture", topicsText = "Genesis of IoT, Digitization, IT & OT Convergence, Simplified IoT Architecture, Fog, Edge & Cloud, Smart Objects, Sensors & Actuators", sortOrder = 4),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401L", moduleTitle = "Module 5 – Connecting Smart Objects", topicsText = "Communication Criteria, IoT Access Technologies, IEEE 802.15.4, LR-WPAN, LoRaWAN, BLE, Wi-Fi 802.11, Z-Wave, WirelessHART", sortOrder = 5),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401L", moduleTitle = "Module 6 – Application Protocols & IoT Analytics", topicsText = "CoAP, MQTT, Machine Learning for IoT, Big Data Analytics, Edge Streaming Analytics, Network Analytics", sortOrder = 6),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401L", moduleTitle = "Module 7 – IoT in Industry", topicsText = "Manufacturing, Smart & Connected Cities, Transportation, Healthcare and Retail", sortOrder = 7),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401L", moduleTitle = "Module 8 – Contemporary Issues", topicsText = "Guest Lectures on Industrial IoT (IIoT)", sortOrder = 8),
        // ISWE401P
        AcademicSyllabusModuleEntity(courseCode = "ISWE401P", moduleTitle = "Experiment 1 – Arduino Uno LED", topicsText = "Arduino Uno Board – LED control", sortOrder = 1),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401P", moduleTitle = "Experiment 2 – Sensors & Actuators", topicsText = "Arduino Uno sensor input and actuator switching", sortOrder = 2),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401P", moduleTitle = "Experiment 3 – Temp, Humidity & LCD", topicsText = "Read Temperature and Humidity Values and Display on LCD", sortOrder = 3),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401P", moduleTitle = "Experiment 4 – Water Tank Monitoring", topicsText = "Ultrasonic Sensor Water Tank Monitoring System", sortOrder = 4),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401P", moduleTitle = "Experiment 5 – Obstacle Detection", topicsText = "Obstacle Detection System using Arduino Uno", sortOrder = 5),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401P", moduleTitle = "Experiment 6 – NodeMCU Auto Light", topicsText = "Automatic Light Enable System Based on Occupancy Sensor", sortOrder = 6),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401P", moduleTitle = "Experiment 7 – Smart Irrigation", topicsText = "Automated Irrigation Integrated with ThingSpeak / Blynk", sortOrder = 7),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401P", moduleTitle = "Experiment 8 – 8051 Embedded C", topicsText = "8051 Embedded C Programs", sortOrder = 8),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401P", moduleTitle = "Experiment 9 – 8051 Servo Motor", topicsText = "8051 Embedded C Programs for Servo Motor Interfacing", sortOrder = 9),
        AcademicSyllabusModuleEntity(courseCode = "ISWE401P", moduleTitle = "Experiment 10 – Zigbee Topologies", topicsText = "Implement Different Topologies Using Zigbee Protocol", sortOrder = 10),
        // ISTS202P
        AcademicSyllabusModuleEntity(courseCode = "ISTS202P", moduleTitle = "Module 1 – Logical Reasoning Puzzles", topicsText = "Advanced Puzzles, Sudoku, Mind-Bender Word Puzzles, Anagrams, Rebus Puzzles", sortOrder = 1),
        AcademicSyllabusModuleEntity(courseCode = "ISTS202P", moduleTitle = "Module 2 – Logical Connectives, Syllogism & Venn", topicsText = "Logical Connectives, Venn Diagrams", sortOrder = 2),
        AcademicSyllabusModuleEntity(courseCode = "ISTS202P", moduleTitle = "Module 3 – Permutation, Combination & Probability", topicsText = "Counting Principle, Permutation, Combination, Circular Permutation, Probability 01 & 02", sortOrder = 3),
        AcademicSyllabusModuleEntity(courseCode = "ISTS202P", moduleTitle = "Module 4 – Quantitative Aptitude", topicsText = "Logarithms, AP, GP, Geometry, Mensuration, Coded Inequalities", sortOrder = 4),
        AcademicSyllabusModuleEntity(courseCode = "ISTS202P", moduleTitle = "Module 5 – Image Interpretation", topicsText = "Image Interpretation Methods 1.1 & 1.2", sortOrder = 5),
        AcademicSyllabusModuleEntity(courseCode = "ISTS202P", moduleTitle = "Module 6 – Critical Reasoning Advanced", topicsText = "Premise, Assumption & Conclusion, Strengthening & Weakening Statements, Mimic the Pattern", sortOrder = 6),
        AcademicSyllabusModuleEntity(courseCode = "ISTS202P", moduleTitle = "Module 7 – Recruitment Essentials", topicsText = "Mock Interviews, Guesstimation, Case Study & Situational, Skype/Telephonic, Panel & Stress Interviews", sortOrder = 7),
        AcademicSyllabusModuleEntity(courseCode = "ISTS202P", moduleTitle = "Module 8 – Problem Solving & Algorithmic Skills", topicsText = "Writing, Reading, Active Listening, Speaking (3 Ps), Decision Making, Customer Centricity, Plan & Organize, Problem Solving, Think Algo 1.1–1.3", sortOrder = 8)
    )

    val INTERNALS = listOf(
        // Web Technology (60)
        AcademicInternalItemEntity(courseCode = "ISWE206L", courseTitle = "Web Technology", totalMax = 60, itemName = "CAT 1", maxMarks = 15f, sortOrder = 1),
        AcademicInternalItemEntity(courseCode = "ISWE206L", courseTitle = "Web Technology", totalMax = 60, itemName = "CAT 2", maxMarks = 15f, sortOrder = 2),
        AcademicInternalItemEntity(courseCode = "ISWE206L", courseTitle = "Web Technology", totalMax = 60, itemName = "Quiz 1", maxMarks = 10f, sortOrder = 3),
        AcademicInternalItemEntity(courseCode = "ISWE206L", courseTitle = "Web Technology", totalMax = 60, itemName = "Quiz 2", maxMarks = 10f, sortOrder = 4),
        AcademicInternalItemEntity(courseCode = "ISWE206L", courseTitle = "Web Technology", totalMax = 60, itemName = "Quiz 3", maxMarks = 10f, sortOrder = 5),
        // Web Technology Lab (100)
        AcademicInternalItemEntity(courseCode = "ISWE206P", courseTitle = "Web Technology Lab", totalMax = 100, itemName = "CAT 1", maxMarks = 10f, sortOrder = 1),
        AcademicInternalItemEntity(courseCode = "ISWE206P", courseTitle = "Web Technology Lab", totalMax = 100, itemName = "CAT 2", maxMarks = 10f, sortOrder = 2),
        AcademicInternalItemEntity(courseCode = "ISWE206P", courseTitle = "Web Technology Lab", totalMax = 100, itemName = "Assessment 1", maxMarks = 10f, sortOrder = 3),
        AcademicInternalItemEntity(courseCode = "ISWE206P", courseTitle = "Web Technology Lab", totalMax = 100, itemName = "Assessment 2", maxMarks = 10f, sortOrder = 4),
        AcademicInternalItemEntity(courseCode = "ISWE206P", courseTitle = "Web Technology Lab", totalMax = 100, itemName = "Assessment 3", maxMarks = 10f, sortOrder = 5),
        AcademicInternalItemEntity(courseCode = "ISWE206P", courseTitle = "Web Technology Lab", totalMax = 100, itemName = "Assessment 4", maxMarks = 10f, sortOrder = 6),
        AcademicInternalItemEntity(courseCode = "ISWE206P", courseTitle = "Web Technology Lab", totalMax = 100, itemName = "Assessment 5", maxMarks = 10f, sortOrder = 7),
        AcademicInternalItemEntity(courseCode = "ISWE206P", courseTitle = "Web Technology Lab", totalMax = 100, itemName = "Course-Based Project", maxMarks = 30f, sortOrder = 8),
        // Design Pattern (60)
        AcademicInternalItemEntity(courseCode = "ISWE404L", courseTitle = "Design Pattern", totalMax = 60, itemName = "CAT 1", maxMarks = 15f, sortOrder = 1),
        AcademicInternalItemEntity(courseCode = "ISWE404L", courseTitle = "Design Pattern", totalMax = 60, itemName = "CAT 2", maxMarks = 15f, sortOrder = 2),
        AcademicInternalItemEntity(courseCode = "ISWE404L", courseTitle = "Design Pattern", totalMax = 60, itemName = "Course Project", maxMarks = 30f, sortOrder = 3),
        // Network and Information Security (60)
        AcademicInternalItemEntity(courseCode = "ISWE405L", courseTitle = "Network and Information Security", totalMax = 60, itemName = "CAT 1", maxMarks = 15f, sortOrder = 1),
        AcademicInternalItemEntity(courseCode = "ISWE405L", courseTitle = "Network and Information Security", totalMax = 60, itemName = "CAT 2", maxMarks = 15f, sortOrder = 2),
        AcademicInternalItemEntity(courseCode = "ISWE405L", courseTitle = "Network and Information Security", totalMax = 60, itemName = "Case Study", maxMarks = 10f, sortOrder = 3),
        AcademicInternalItemEntity(courseCode = "ISWE405L", courseTitle = "Network and Information Security", totalMax = 60, itemName = "Quiz 1", maxMarks = 10f, sortOrder = 4),
        AcademicInternalItemEntity(courseCode = "ISWE405L", courseTitle = "Network and Information Security", totalMax = 60, itemName = "Quiz 2", maxMarks = 10f, sortOrder = 5),
        // UI & UX Design (60)
        AcademicInternalItemEntity(courseCode = "ISWE407L", courseTitle = "User Interface and User Experience Design", totalMax = 60, itemName = "CAT 1", maxMarks = 15f, sortOrder = 1),
        AcademicInternalItemEntity(courseCode = "ISWE407L", courseTitle = "User Interface and User Experience Design", totalMax = 60, itemName = "CAT 2", maxMarks = 15f, sortOrder = 2),
        AcademicInternalItemEntity(courseCode = "ISWE407L", courseTitle = "User Interface and User Experience Design", totalMax = 60, itemName = "Course Project", maxMarks = 20f, sortOrder = 3),
        AcademicInternalItemEntity(courseCode = "ISWE407L", courseTitle = "User Interface and User Experience Design", totalMax = 60, itemName = "Quiz 1", maxMarks = 10f, sortOrder = 4),
        // UI & UX Design Lab (100)
        AcademicInternalItemEntity(courseCode = "ISWE407P", courseTitle = "User Interface and User Experience Design Lab", totalMax = 100, itemName = "Assessment 1", maxMarks = 10f, sortOrder = 1),
        AcademicInternalItemEntity(courseCode = "ISWE407P", courseTitle = "User Interface and User Experience Design Lab", totalMax = 100, itemName = "Assessment 2", maxMarks = 10f, sortOrder = 2),
        AcademicInternalItemEntity(courseCode = "ISWE407P", courseTitle = "User Interface and User Experience Design Lab", totalMax = 100, itemName = "Assessment 3", maxMarks = 10f, sortOrder = 3),
        AcademicInternalItemEntity(courseCode = "ISWE407P", courseTitle = "User Interface and User Experience Design Lab", totalMax = 100, itemName = "Assessment 4", maxMarks = 10f, sortOrder = 4),
        AcademicInternalItemEntity(courseCode = "ISWE407P", courseTitle = "User Interface and User Experience Design Lab", totalMax = 100, itemName = "Assessment 5", maxMarks = 10f, sortOrder = 5),
        AcademicInternalItemEntity(courseCode = "ISWE407P", courseTitle = "User Interface and User Experience Design Lab", totalMax = 100, itemName = "Assessment 6", maxMarks = 10f, sortOrder = 6),
        AcademicInternalItemEntity(courseCode = "ISWE407P", courseTitle = "User Interface and User Experience Design Lab", totalMax = 100, itemName = "Assessment 7", maxMarks = 10f, sortOrder = 7),
        AcademicInternalItemEntity(courseCode = "ISWE407P", courseTitle = "User Interface and User Experience Design Lab", totalMax = 100, itemName = "Assessment 8", maxMarks = 10f, sortOrder = 8),
        AcademicInternalItemEntity(courseCode = "ISWE407P", courseTitle = "User Interface and User Experience Design Lab", totalMax = 100, itemName = "Assessment 9", maxMarks = 10f, sortOrder = 9),
        AcademicInternalItemEntity(courseCode = "ISWE407P", courseTitle = "User Interface and User Experience Design Lab", totalMax = 100, itemName = "Assessment 10", maxMarks = 10f, sortOrder = 10),
        // Soft Computing (60)
        AcademicInternalItemEntity(courseCode = "ISWE308L", courseTitle = "Soft Computing", totalMax = 60, itemName = "CAT 1", maxMarks = 15f, sortOrder = 1),
        AcademicInternalItemEntity(courseCode = "ISWE308L", courseTitle = "Soft Computing", totalMax = 60, itemName = "CAT 2", maxMarks = 15f, sortOrder = 2),
        AcademicInternalItemEntity(courseCode = "ISWE308L", courseTitle = "Soft Computing", totalMax = 60, itemName = "Course Project", maxMarks = 30f, sortOrder = 3),
        // Embedded System and IoT (60)
        AcademicInternalItemEntity(courseCode = "ISWE401L", courseTitle = "Embedded System and IoT", totalMax = 60, itemName = "CAT 1", maxMarks = 15f, sortOrder = 1),
        AcademicInternalItemEntity(courseCode = "ISWE401L", courseTitle = "Embedded System and IoT", totalMax = 60, itemName = "CAT 2", maxMarks = 15f, sortOrder = 2),
        AcademicInternalItemEntity(courseCode = "ISWE401L", courseTitle = "Embedded System and IoT", totalMax = 60, itemName = "Quiz 1", maxMarks = 10f, sortOrder = 3),
        AcademicInternalItemEntity(courseCode = "ISWE401L", courseTitle = "Embedded System and IoT", totalMax = 60, itemName = "Quiz 2", maxMarks = 10f, sortOrder = 4),
        AcademicInternalItemEntity(courseCode = "ISWE401L", courseTitle = "Embedded System and IoT", totalMax = 60, itemName = "Quiz 3", maxMarks = 10f, sortOrder = 5),
        // Embedded System and IoT Lab (100)
        AcademicInternalItemEntity(courseCode = "ISWE401P", courseTitle = "Embedded System and IoT Lab", totalMax = 100, itemName = "Midterm", maxMarks = 20f, sortOrder = 1),
        AcademicInternalItemEntity(courseCode = "ISWE401P", courseTitle = "Embedded System and IoT Lab", totalMax = 100, itemName = "Assessment 1", maxMarks = 10f, sortOrder = 2),
        AcademicInternalItemEntity(courseCode = "ISWE401P", courseTitle = "Embedded System and IoT Lab", totalMax = 100, itemName = "Assessment 2", maxMarks = 10f, sortOrder = 3),
        AcademicInternalItemEntity(courseCode = "ISWE401P", courseTitle = "Embedded System and IoT Lab", totalMax = 100, itemName = "Assessment 3", maxMarks = 10f, sortOrder = 4),
        AcademicInternalItemEntity(courseCode = "ISWE401P", courseTitle = "Embedded System and IoT Lab", totalMax = 100, itemName = "Assessment 4", maxMarks = 10f, sortOrder = 5),
        AcademicInternalItemEntity(courseCode = "ISWE401P", courseTitle = "Embedded System and IoT Lab", totalMax = 100, itemName = "Assessment 5", maxMarks = 10f, sortOrder = 6),
        AcademicInternalItemEntity(courseCode = "ISWE401P", courseTitle = "Embedded System and IoT Lab", totalMax = 100, itemName = "Course-Based Design Project", maxMarks = 30f, sortOrder = 7),
        // Qualitative Skills Practice II (60)
        AcademicInternalItemEntity(courseCode = "ISTS202P", courseTitle = "Qualitative Skills Practice II", totalMax = 60, itemName = "CAT 1", maxMarks = 15f, sortOrder = 1),
        AcademicInternalItemEntity(courseCode = "ISTS202P", courseTitle = "Qualitative Skills Practice II", totalMax = 60, itemName = "CAT 2", maxMarks = 15f, sortOrder = 2),
        AcademicInternalItemEntity(courseCode = "ISTS202P", courseTitle = "Qualitative Skills Practice II", totalMax = 60, itemName = "Quiz 1", maxMarks = 15f, sortOrder = 3),
        AcademicInternalItemEntity(courseCode = "ISTS202P", courseTitle = "Qualitative Skills Practice II", totalMax = 60, itemName = "Quiz 2", maxMarks = 15f, sortOrder = 4)
    )
}
