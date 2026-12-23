-- ============================================================================
-- Campus Placement Management Portal - MySQL 8 Sample Data Script
-- Database: campus_placement_portal
-- Run AFTER database/schema.sql. Safe to skip if using Spring Boot auto-seed
-- (DataInitializer also inserts identical demo data when `users` is empty).
--
-- Demo Login Credentials (BCrypt-hashed passwords below):
--   Admin     : admin             / admin123
--   Officer   : officer           / officer123
--   Recruiter : recruiter         / recruiter123  (Approved - TCS Digital)
--   Recruiter : recruiter_msft    / recruiter123  (Approved - Microsoft India)
--   Recruiter : recruiter_pending / recruiter123  (Pending Approval - Qualcomm)
--   Student   : student           / student123    (Approved - Aarav Sharma)
--   Others    : diya.verma, kabir.singh, sneha.patel, aditya.nair (PENDING),
--               isha.gupta, vikas.reddy, neha.kapoor (PENDING) / student123
-- ============================================================================

USE campus_placement_portal;

-- 1. Departments
INSERT IGNORE INTO departments (id, name, code, hod_name, courses, description) VALUES
(1, 'Computer Science & Engineering', 'CSE', 'Dr. Rajesh Sharma', 'B.Tech CSE, M.Tech CSE, B.Tech AI & ML', 'Software engineering, AI, cloud computing and data systems.'),
(2, 'Information Technology', 'IT', 'Dr. Meera Iyer', 'B.Tech IT, M.Tech Cybersecurity', 'Web technologies, networking, enterprise systems and security.'),
(3, 'Electronics & Communication', 'ECE', 'Dr. Arvind Kulkarni', 'B.Tech ECE, M.Tech VLSI', 'Embedded systems, VLSI design, IoT and telecommunications.'),
(4, 'Mechanical Engineering', 'ME', 'Dr. Suresh Patil', 'B.Tech ME, M.Tech Robotics', 'CAD/CAM, thermal systems, manufacturing and robotics.'),
(5, 'Management Studies', 'MBA', 'Dr. Kavita Nair', 'MBA Finance, MBA Marketing, MBA HR', 'Business analytics, strategy, finance and leadership.');

-- 2. Users (BCrypt hashes generated with Spring Security BCryptPasswordEncoder)
INSERT IGNORE INTO users (id, username, email, password, role, full_name, phone, enabled) VALUES
(1,  'admin',             'admin@university.edu',        '$2a$10$75oGOCqly5nFUqbUCVQXKe.8FEHw59NhMkjOjlvvRHwEHks3WZEri', 'ADMIN',     'Dr. Vikram Deshmukh', '9800011100', TRUE),
(2,  'officer',           'officer@university.edu',      '$2a$10$eLn43TxYh3vn03YeDb6A.eHEeoBNQNa6BJnE0Yo860RixRJhKOa16', 'OFFICER',   'Prof. Ananya Rao',    '9800011101', TRUE),
(3,  'recruiter',         'recruiter@tcs-demo.com',      '$2a$10$RDkOy7Yeq/JtxFj0b.IrzODqma0V79eLZAAtH.oUtw1AlnCKI/wdi', 'RECRUITER', 'Rohan Mehta',         '9811122233', TRUE),
(4,  'recruiter_msft',    'talent@msft-demo.com',        '$2a$10$RDkOy7Yeq/JtxFj0b.IrzODqma0V79eLZAAtH.oUtw1AlnCKI/wdi', 'RECRUITER', 'Priya Menon',         '9811122244', TRUE),
(5,  'recruiter_pending', 'hr@qualcomm-demo.com',        '$2a$10$RDkOy7Yeq/JtxFj0b.IrzODqma0V79eLZAAtH.oUtw1AlnCKI/wdi', 'RECRUITER', 'Siddharth Joshi',     '9811122255', TRUE),
(6,  'student',           'aarav.sharma@university.edu', '$2a$10$h1DTpL5.w3Y8EdaP/CWixOwiudR6nZfbsvPjraQpkbWdqI8jnrg1y', 'STUDENT',   'Aarav Sharma',        '9822200001', TRUE),
(7,  'diya.verma',        'diya.verma@university.edu',   '$2a$10$h1DTpL5.w3Y8EdaP/CWixOwiudR6nZfbsvPjraQpkbWdqI8jnrg1y', 'STUDENT',   'Diya Verma',          '9822200002', TRUE),
(8,  'kabir.singh',       'kabir.singh@university.edu',  '$2a$10$h1DTpL5.w3Y8EdaP/CWixOwiudR6nZfbsvPjraQpkbWdqI8jnrg1y', 'STUDENT',   'Kabir Singh',         '9822200003', TRUE),
(9,  'sneha.patel',       'sneha.patel@university.edu',  '$2a$10$h1DTpL5.w3Y8EdaP/CWixOwiudR6nZfbsvPjraQpkbWdqI8jnrg1y', 'STUDENT',   'Sneha Patel',         '9822200004', TRUE),
(10, 'aditya.nair',       'aditya.nair@university.edu',  '$2a$10$h1DTpL5.w3Y8EdaP/CWixOwiudR6nZfbsvPjraQpkbWdqI8jnrg1y', 'STUDENT',   'Aditya Nair',         '9822200005', TRUE),
(11, 'isha.gupta',        'isha.gupta@university.edu',   '$2a$10$h1DTpL5.w3Y8EdaP/CWixOwiudR6nZfbsvPjraQpkbWdqI8jnrg1y', 'STUDENT',   'Isha Gupta',          '9822200006', TRUE),
(12, 'vikas.reddy',       'vikas.reddy@university.edu',  '$2a$10$h1DTpL5.w3Y8EdaP/CWixOwiudR6nZfbsvPjraQpkbWdqI8jnrg1y', 'STUDENT',   'Vikas Reddy',         '9822200007', TRUE),
(13, 'neha.kapoor',       'neha.kapoor@university.edu',  '$2a$10$h1DTpL5.w3Y8EdaP/CWixOwiudR6nZfbsvPjraQpkbWdqI8jnrg1y', 'STUDENT',   'Neha Kapoor',         '9822200008', TRUE);

-- 3. Placement Officers
INSERT IGNORE INTO placement_officers (id, user_id, department_id, employee_id, designation, office_location) VALUES
(1, 2, 1, 'TPO-001', 'Head - Training & Placement Cell', 'Placement Block, Room 204');

-- 4. Companies
INSERT IGNORE INTO companies (id, name, industry, website, location, description, hr_email, hr_phone) VALUES
(1, 'TCS Digital',         'IT Services & Consulting',  'https://www.tcs.com',      'Bengaluru, India',    'Leading global IT services, consulting and business solutions organization.', 'campus@tcs-demo.com',       '080-66001122'),
(2, 'Infosys',             'IT Services & Digital',     'https://www.infosys.com',  'Hyderabad, India',    'Global leader in next-generation digital services and consulting.',            'careers@infosys-demo.com',  '040-66554433'),
(3, 'Microsoft India',     'Cloud & Software',          'https://www.microsoft.com','Hyderabad / Noida',   'Empowering every person and organization through Azure, AI and dev tools.',   'university@msft-demo.com',  '040-77889900'),
(4, 'Deloitte Consulting', 'Consulting & Analytics',    'https://www.deloitte.com', 'Mumbai, India',       'Strategy, analytics, cloud and cybersecurity advisory solutions.',            'campus@deloitte-demo.com',  '022-61122334'),
(5, 'Qualcomm',            'Semiconductors & Wireless', 'https://www.qualcomm.com', 'Bengaluru / Chennai', 'Wireless technology innovator driving 5G, mobile and automotive electronics.','talent@qualcomm-demo.com',  '080-77112233'),
(6, 'Amazon',              'E-Commerce & Cloud (AWS)',  'https://www.amazon.jobs',  'Bengaluru, India',    'Scalable cloud infrastructure, logistics and AI consumer products.',            'univ-hiring@amazon-demo.com','080-44556677');

-- 5. Recruiters
INSERT IGNORE INTO recruiters (id, user_id, company_id, designation, approval_status, approved_by, approved_at) VALUES
(1, 3, 1, 'Senior Talent Acquisition Lead', 'APPROVED', 'Dr. Vikram Deshmukh', DATE_SUB(NOW(), INTERVAL 15 DAY)),
(2, 4, 3, 'University Recruiting Partner',  'APPROVED', 'Dr. Vikram Deshmukh', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(3, 5, 5, 'Campus Hiring Manager',          'PENDING',  NULL, NULL);

-- 6. Students
INSERT IGNORE INTO students (id, user_id, department_id, roll_number, course, academic_year, tenth_percentage, twelfth_percentage, cgpa, active_backlogs, skills, address, verified, approval_status, placement_status) VALUES
(1, 6,  1, 'CSE2026001', 'B.Tech CSE',     '2026-2027', 92.40, 90.80, 8.92, 0, 'Java, Spring Boot, MySQL, DSA, Docker',     'University Hostel, Academic City', TRUE,  'APPROVED', 'UNPLACED'),
(2, 7,  1, 'CSE2026002', 'B.Tech AI & ML', '2026-2027', 95.00, 93.20, 9.34, 0, 'Python, Machine Learning, Java, SQL, Cloud','University Hostel, Academic City', TRUE,  'APPROVED', 'PLACED'),
(3, 8,  2, 'IT2026005',  'B.Tech IT',      '2026-2027', 86.50, 84.00, 8.15, 0, 'Java, Hibernate, JavaScript, Bootstrap',    'University Hostel, Academic City', TRUE,  'APPROVED', 'PLACED'),
(4, 9,  3, 'ECE2026011', 'B.Tech ECE',     '2026-2027', 88.00, 85.60, 8.48, 0, 'C++, Embedded C, VLSI, Verilog, Python',    'University Hostel, Academic City', TRUE,  'APPROVED', 'UNPLACED'),
(5, 10, 4, 'ME2026008',  'B.Tech ME',      '2026-2027', 78.20, 74.50, 7.10, 1, 'AutoCAD, SolidWorks, Python, Analysis',     'University Hostel, Academic City', FALSE, 'PENDING',  'UNPLACED'),
(6, 11, 5, 'MBA2026003', 'MBA Finance',    '2026-2027', 89.00, 91.00, 8.65, 0, 'Financial Modeling, Excel, SQL, Power BI',  'University Hostel, Academic City', TRUE,  'APPROVED', 'PLACED'),
(7, 12, 1, 'CSE2026014', 'B.Tech CSE',     '2026-2027', 82.00, 79.50, 7.85, 0, 'Java, Spring MVC, REST APIs, Linux, MySQL', 'University Hostel, Academic City', TRUE,  'APPROVED', 'UNPLACED'),
(8, 13, 2, 'IT2026019',  'B.Tech IT',      '2026-2027', 71.00, 68.50, 6.20, 2, 'HTML, CSS, JavaScript, Manual Testing',     'University Hostel, Academic City', FALSE, 'PENDING',  'UNPLACED');

-- 7. Placement Drives
INSERT IGNORE INTO placement_drives (id, company_id, department_id, created_by_user_id, title, job_role, job_description, job_type, location, salary_package, academic_year, drive_date, application_deadline, max_applicants, status) VALUES
(1, 1, NULL, 3, 'TCS Digital Campus Hiring 2026',    'Software Systems Engineer',    'Build enterprise cloud-native Java and Spring Boot applications for global clients.', 'Full-Time', 'Bengaluru / Pune / Hyderabad', 9.50,  '2026-2027', DATE_ADD(CURDATE(), INTERVAL 14 DAY), DATE_ADD(CURDATE(), INTERVAL 8 DAY),  120, 'OPEN'),
(2, 3, 1,    4, 'Microsoft University SWE Drive',    'Software Development Engineer','Design and ship scalable distributed services on Azure and AI platforms.',            'Full-Time', 'Hyderabad / Noida',            28.00, '2026-2027', DATE_ADD(CURDATE(), INTERVAL 21 DAY), DATE_ADD(CURDATE(), INTERVAL 12 DAY),  80, 'OPEN'),
(3, 2, NULL, 2, 'Infosys Specialist Programmer',     'Specialist Programmer',        'Work on microservices, DevOps automation, cloud modernization and AI engineering.',     'Full-Time', 'Hyderabad / Mysuru',           8.00,  '2026-2027', DATE_ADD(CURDATE(), INTERVAL 18 DAY), DATE_ADD(CURDATE(), INTERVAL 10 DAY), 150, 'OPEN'),
(4, 4, 5,    2, 'Deloitte Risk & Analytics Analyst', 'Business Technology Analyst',  'Advise Fortune 500 leadership on analytics strategy, ERP and cloud governance.',      'Full-Time', 'Mumbai / Gurugram',            11.50, '2026-2027', DATE_ADD(CURDATE(), INTERVAL 25 DAY), DATE_ADD(CURDATE(), INTERVAL 15 DAY), 100, 'OPEN'),
(5, 5, 3,    2, 'Qualcomm Embedded Systems Hiring',  'Associate Engineer - Embedded','Work on Snapdragon firmware, 5G modem validation and embedded drivers.',              'Full-Time', 'Bengaluru / Chennai',          18.50, '2026-2027', DATE_ADD(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 20 DAY),  60, 'UPCOMING'),
(6, 6, 1,    2, 'Amazon Early Career SDE Drive',     'SDE-1',                        'Completed early-career hiring drive for Semester 1.',                                 'Full-Time', 'Bengaluru, India',             24.00, '2026-2027', DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 30 DAY), 100, 'COMPLETED');

-- 8. Eligibility Criteria
INSERT IGNORE INTO eligibility_criteria (id, drive_id, min_tenth_percentage, min_twelfth_percentage, min_cgpa, max_backlogs, allowed_departments, allowed_years, additional_requirements) VALUES
(1, 1, 70.00, 70.00, 7.00, 0, 'CSE,IT,ECE', '2026-2027', 'Strong fundamentals in OOP, SQL, and DSA.'),
(2, 2, 80.00, 80.00, 8.00, 0, 'CSE,IT',     '2026-2027', 'Proficiency in Java, C++, Python or C# and problem solving.'),
(3, 3, 65.00, 65.00, 6.50, 0, 'ALL',        '2026-2027', 'Open to all branches with coding aptitude and SQL basics.'),
(4, 4, 70.00, 70.00, 7.00, 0, 'CSE,IT,MBA', '2026-2027', 'Strong analytical, communication, and presentation skills.'),
(5, 5, 75.00, 75.00, 7.50, 0, 'ECE,CSE',    '2026-2027', 'Hands-on experience with C/C++ or microcontrollers.'),
(6, 6, 75.00, 75.00, 7.50, 0, 'CSE,IT',     '2026-2027', 'Completed drive for 2026-2027 cohort.');

-- 9. Applications
INSERT IGNORE INTO applications (id, drive_id, student_id, status, eligibility_passed, eligibility_remarks, cover_note, recruiter_remarks) VALUES
(1, 1, 1, 'SHORTLISTED',         TRUE, 'You meet all eligibility criteria for this placement drive.', 'Strong Spring Boot and MySQL project portfolio.', 'Shortlisted after aptitude screening.'),
(2, 2, 1, 'INTERVIEW_SCHEDULED', TRUE, 'You meet all eligibility criteria for this placement drive.', 'Built distributed REST services and solved 400+ DSA problems.', 'Cleared online coding round with 94%.'),
(3, 6, 2, 'SELECTED',            TRUE, 'You meet all eligibility criteria for this placement drive.', 'Passionate about cloud scalability and ML systems.', 'Excellent performance across all 3 technical rounds.'),
(4, 1, 3, 'SELECTED',            TRUE, 'You meet all eligibility criteria for this placement drive.', 'Experienced in enterprise Java and web apps.', 'Strong practical engineering skills.'),
(5, 4, 6, 'SELECTED',            TRUE, 'You meet all eligibility criteria for this placement drive.', 'Specialization in financial modeling and BI analytics.', 'Top case-study presentation.'),
(6, 3, 4, 'UNDER_REVIEW',        TRUE, 'You meet all eligibility criteria for this placement drive.', 'Strong programming fundamentals alongside ECE core.', 'Profile under panel review.'),
(7, 1, 7, 'APPLIED',             TRUE, 'You meet all eligibility criteria for this placement drive.', 'Interested in full-stack Java engineering roles.', NULL);

-- 10. Interviews
INSERT IGNORE INTO interviews (id, application_id, round_name, round_type, scheduled_at, mode, venue_or_link, interviewer_name, result, feedback) VALUES
(1, 2, 'Technical Round 1 - DSA & System Design', 'TECHNICAL', DATE_ADD(NOW(), INTERVAL 3 DAY),  'ONLINE',  'https://teams.microsoft.com/l/meetup-join/campus-demo', 'Priya Menon & Karthik Rao', 'PENDING', NULL),
(2, 1, 'Aptitude & Coding Assessment',            'APTITUDE',  DATE_ADD(NOW(), INTERVAL 5 DAY),  'OFFLINE', 'Placement Seminar Hall B, Academic Block 2',            'TCS Campus Panel',          'PENDING', NULL),
(3, 3, 'Final Bar Raiser & HR Round',             'HR',        DATE_SUB(NOW(), INTERVAL 14 DAY), 'ONLINE',  'https://chime.aws/amazon-campus-final',                 'Amazon Hiring Committee',   'PASSED',  'Strong leadership principles demonstrated.');

-- 11. Placement Results
INSERT IGNORE INTO placement_results (id, application_id, student_id, drive_id, company_id, result_status, offered_package, offer_letter_ref, joining_date, remarks) VALUES
(1, 3, 2, 6, 6, 'SELECTED', 24.00, 'AMZ-2026-IND-0412', DATE_ADD(CURDATE(), INTERVAL 6 MONTH), 'Full-time SDE-1 offer accepted by candidate.'),
(2, 4, 3, 1, 1, 'SELECTED',  9.50, 'TCS-DIG-2026-1187', DATE_ADD(CURDATE(), INTERVAL 5 MONTH), 'TCS Digital Ninja-Plus offer issued.'),
(3, 5, 6, 4, 4, 'SELECTED', 11.50, 'DEL-BTA-2026-0834', DATE_ADD(CURDATE(), INTERVAL 4 MONTH), 'Business Technology Analyst offer declared.');

-- 12. Notifications
INSERT IGNORE INTO notifications (id, user_id, target_role, title, message, notification_type, related_drive_id, is_read) VALUES
(1, 6,    'STUDENT', 'Interview Scheduled: Microsoft India',       'Your Technical Round 1 is scheduled in 3 days via Microsoft Teams.',                      'INTERVIEW',    2,    FALSE),
(2, 6,    'STUDENT', 'Shortlisted for TCS Digital!',               'Congratulations! You have been shortlisted for the TCS Digital assessment.',              'SHORTLIST',    1,    FALSE),
(3, 1,    'ADMIN',   'Recruiter Approval Required',                'Siddharth Joshi from Qualcomm is awaiting admin approval.',                               'SYSTEM',       NULL, FALSE),
(4, 1,    'ADMIN',   '2 Student Registrations Pending Approval',   'Aditya Nair (ME2026008) and Neha Kapoor (IT2026019) require admin approval.',             'SYSTEM',       NULL, FALSE),
(5, 2,    'OFFICER', '2 Student Profiles Pending Verification',    'Aditya Nair (ME2026008) and Neha Kapoor (IT2026019) require academic verification.',      'SYSTEM',       NULL, FALSE),
(6, NULL, 'ALL',     'Placement Season 2026-2027 Now Open!',       'Keep your academic profile and PDF resume updated before applying to campus drives.',     'ANNOUNCEMENT', NULL, FALSE);
