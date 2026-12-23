package com.example.campusplacement.config;

import com.example.campusplacement.entity.*;
import com.example.campusplacement.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;
    private final RecruiterRepository recruiterRepository;
    private final PlacementOfficerRepository officerRepository;
    private final PlacementDriveRepository driveRepository;
    private final EligibilityCriteriaRepository criteriaRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final PlacementResultRepository resultRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           DepartmentRepository departmentRepository,
                           CompanyRepository companyRepository,
                           StudentRepository studentRepository,
                           RecruiterRepository recruiterRepository,
                           PlacementOfficerRepository officerRepository,
                           PlacementDriveRepository driveRepository,
                           EligibilityCriteriaRepository criteriaRepository,
                           ApplicationRepository applicationRepository,
                           InterviewRepository interviewRepository,
                           PlacementResultRepository resultRepository,
                           NotificationRepository notificationRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.companyRepository = companyRepository;
        this.studentRepository = studentRepository;
        this.recruiterRepository = recruiterRepository;
        this.officerRepository = officerRepository;
        this.driveRepository = driveRepository;
        this.criteriaRepository = criteriaRepository;
        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
        this.resultRepository = resultRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled || userRepository.count() > 0) {
            return;
        }

        log.info("Seeding initial data for Campus Placement Management Portal...");

        // 1. Departments
        Department cse = departmentRepository.save(new Department(
                "Computer Science & Engineering", "CSE", "Dr. Rajesh Sharma",
                "B.Tech CSE, M.Tech CSE, B.Tech AI & ML", "Software engineering, AI, cloud computing and data systems."
        ));
        Department it = departmentRepository.save(new Department(
                "Information Technology", "IT", "Dr. Meera Iyer",
                "B.Tech IT, M.Tech Cybersecurity", "Web technologies, networking, enterprise systems and security."
        ));
        Department ece = departmentRepository.save(new Department(
                "Electronics & Communication", "ECE", "Dr. Arvind Kulkarni",
                "B.Tech ECE, M.Tech VLSI", "Embedded systems, VLSI design, IoT and telecommunications."
        ));
        Department me = departmentRepository.save(new Department(
                "Mechanical Engineering", "ME", "Dr. Suresh Patil",
                "B.Tech ME, M.Tech Robotics", "CAD/CAM, thermal systems, manufacturing and robotics."
        ));
        Department mba = departmentRepository.save(new Department(
                "Management Studies", "MBA", "Dr. Kavita Nair",
                "MBA Finance, MBA Marketing, MBA HR", "Business analytics, strategy, finance and leadership."
        ));

        // 2. Core Accounts (Admin + Placement Officer)
        User adminUser = userRepository.save(new User(
                "admin", "admin@university.edu", passwordEncoder.encode("admin123"),
                Role.ADMIN, "Dr. Vikram Deshmukh", "9800011100"
        ));

        User officerUser = userRepository.save(new User(
                "officer", "officer@university.edu", passwordEncoder.encode("officer123"),
                Role.OFFICER, "Prof. Ananya Rao", "9800011101"
        ));
        PlacementOfficer officer = new PlacementOfficer();
        officer.setUser(officerUser);
        officer.setDepartment(cse);
        officer.setEmployeeId("TPO-001");
        officer.setDesignation("Head - Training & Placement Cell");
        officer.setOfficeLocation("Placement Block, Room 204");
        officerRepository.save(officer);

        // 3. Companies
        Company tcs = companyRepository.save(new Company(
                "TCS Digital", "IT Services & Consulting", "https://www.tcs.com", "Bengaluru, India",
                "Leading global IT services, consulting and business solutions organization partnering with the world's largest enterprises.",
                "campus@tcs-demo.com", "080-66001122"
        ));
        Company infosys = companyRepository.save(new Company(
                "Infosys", "IT Services & Digital", "https://www.infosys.com", "Hyderabad, India",
                "Global leader in next-generation digital services and consulting, enabling clients across 56 countries.",
                "careers@infosys-demo.com", "040-66554433"
        ));
        Company microsoft = companyRepository.save(new Company(
                "Microsoft India", "Cloud & Software", "https://www.microsoft.com", "Hyderabad / Noida",
                "Empowering every person and organization on the planet to achieve more through Azure, AI and developer tools.",
                "university@msft-demo.com", "040-77889900"
        ));
        Company deloitte = companyRepository.save(new Company(
                "Deloitte Consulting", "Consulting & Analytics", "https://www.deloitte.com", "Mumbai, India",
                "Global professional services network delivering strategy, analytics, cloud and cybersecurity solutions.",
                "campus@deloitte-demo.com", "022-61122334"
        ));
        Company qualcomm = companyRepository.save(new Company(
                "Qualcomm", "Semiconductors & Wireless", "https://www.qualcomm.com", "Bengaluru / Chennai",
                "World's leading wireless technology innovator driving 5G, mobile computing and automotive electronics.",
                "talent@qualcomm-demo.com", "080-77112233"
        ));
        Company amazon = companyRepository.save(new Company(
                "Amazon", "E-Commerce & Cloud (AWS)", "https://www.amazon.jobs", "Bengaluru, India",
                "Customer-obsessed technology company building scalable cloud infrastructure, logistics and AI products.",
                "univ-hiring@amazon-demo.com", "080-44556677"
        ));

        // 4. Recruiters (1 approved primary demo recruiter, 1 approved second recruiter, 1 pending for admin approval)
        User recruiterUser1 = userRepository.save(new User(
                "recruiter", "recruiter@tcs-demo.com", passwordEncoder.encode("recruiter123"),
                Role.RECRUITER, "Rohan Mehta", "9811122233"
        ));
        Recruiter recruiter1 = new Recruiter();
        recruiter1.setUser(recruiterUser1);
        recruiter1.setCompany(tcs);
        recruiter1.setDesignation("Senior Talent Acquisition Lead");
        recruiter1.setApprovalStatus(ApprovalStatus.APPROVED);
        recruiter1.setApprovedBy(adminUser.getFullName());
        recruiter1.setApprovedAt(LocalDateTime.now().minusDays(15));
        recruiterRepository.save(recruiter1);

        User recruiterUser2 = userRepository.save(new User(
                "recruiter_msft", "talent@msft-demo.com", passwordEncoder.encode("recruiter123"),
                Role.RECRUITER, "Priya Menon", "9811122244"
        ));
        Recruiter recruiter2 = new Recruiter();
        recruiter2.setUser(recruiterUser2);
        recruiter2.setCompany(microsoft);
        recruiter2.setDesignation("University Recruiting Partner");
        recruiter2.setApprovalStatus(ApprovalStatus.APPROVED);
        recruiter2.setApprovedBy(adminUser.getFullName());
        recruiter2.setApprovedAt(LocalDateTime.now().minusDays(10));
        recruiterRepository.save(recruiter2);

        User recruiterUser3 = userRepository.save(new User(
                "recruiter_pending", "hr@qualcomm-demo.com", passwordEncoder.encode("recruiter123"),
                Role.RECRUITER, "Siddharth Joshi", "9811122255"
        ));
        Recruiter recruiter3 = new Recruiter();
        recruiter3.setUser(recruiterUser3);
        recruiter3.setCompany(qualcomm);
        recruiter3.setDesignation("Campus Hiring Manager");
        recruiter3.setApprovalStatus(ApprovalStatus.PENDING);
        recruiterRepository.save(recruiter3);

        // 5. Students (realistic mix across departments, verified/unverified, placed/unplaced)
        Student s1 = createStudent("student", "aarav.sharma@university.edu", "student123",
                "Aarav Sharma", "9822200001", cse, "CSE2026001", "B.Tech CSE", "2026-2027",
                "92.4", "90.8", "8.92", 0, "Java, Spring Boot, MySQL, DSA, React, Docker", true, PlacementStatus.UNPLACED);

        Student s2 = createStudent("diya.verma", "diya.verma@university.edu", "student123",
                "Diya Verma", "9822200002", cse, "CSE2026002", "B.Tech AI & ML", "2026-2027",
                "95.0", "93.2", "9.34", 0, "Python, Machine Learning, Java, SQL, Cloud", true, PlacementStatus.PLACED);

        Student s3 = createStudent("kabir.singh", "kabir.singh@university.edu", "student123",
                "Kabir Singh", "9822200003", it, "IT2026005", "B.Tech IT", "2026-2027",
                "86.5", "84.0", "8.15", 0, "Java, Hibernate, JavaScript, Bootstrap, Git", true, PlacementStatus.PLACED);

        Student s4 = createStudent("sneha.patel", "sneha.patel@university.edu", "student123",
                "Sneha Patel", "9822200004", ece, "ECE2026011", "B.Tech ECE", "2026-2027",
                "88.0", "85.6", "8.48", 0, "C++, Embedded C, VLSI, Verilog, Python", true, PlacementStatus.UNPLACED);

        Student s5 = createStudent("aditya.nair", "aditya.nair@university.edu", "student123",
                "Aditya Nair", "9822200005", me, "ME2026008", "B.Tech ME", "2026-2027",
                "78.2", "74.5", "7.10", 1, "AutoCAD, SolidWorks, Python, Data Analysis", false, PlacementStatus.UNPLACED);

        Student s6 = createStudent("isha.gupta", "isha.gupta@university.edu", "student123",
                "Isha Gupta", "9822200006", mba, "MBA2026003", "MBA Finance", "2026-2027",
                "89.0", "91.0", "8.65", 0, "Financial Modeling, Excel, SQL, Power BI, Tableau", true, PlacementStatus.PLACED);

        Student s7 = createStudent("vikas.reddy", "vikas.reddy@university.edu", "student123",
                "Vikas Reddy", "9822200007", cse, "CSE2026014", "B.Tech CSE", "2026-2027",
                "82.0", "79.5", "7.85", 0, "Java, Spring MVC, REST APIs, Linux, MySQL", true, PlacementStatus.UNPLACED);

        Student s8 = createStudent("neha.kapoor", "neha.kapoor@university.edu", "student123",
                "Neha Kapoor", "9822200008", it, "IT2026019", "B.Tech IT", "2026-2027",
                "71.0", "68.5", "6.20", 2, "HTML, CSS, JavaScript, Manual Testing", false, PlacementStatus.UNPLACED);

        // 6. Placement Drives + Eligibility Criteria
        PlacementDrive d1 = createDrive(tcs, null, recruiterUser1,
                "TCS Digital Campus Hiring 2026", "Software Systems Engineer",
                "Build enterprise cloud-native Java and Spring Boot applications for global banking, retail and healthcare clients. Includes structured mentorship, certification sponsorship and fast-track growth.",
                "Full-Time", "Bengaluru / Pune / Hyderabad", "9.50", "2026-2027",
                LocalDate.now().plusDays(14), LocalDate.now().plusDays(8), 120, DriveStatus.OPEN,
                "70.0", "70.0", "7.0", 0, "CSE,IT,ECE", "2026-2027",
                "Strong fundamentals in OOP, SQL, and Data Structures & Algorithms.");

        PlacementDrive d2 = createDrive(microsoft, cse, recruiterUser2,
                "Microsoft University SWE Drive", "Software Development Engineer",
                "Design and ship scalable distributed services on Azure and AI Copilot platforms. Work alongside principal engineers on real production systems serving millions of users.",
                "Full-Time", "Hyderabad / Noida", "28.00", "2026-2027",
                LocalDate.now().plusDays(21), LocalDate.now().plusDays(12), 80, DriveStatus.OPEN,
                "80.0", "80.0", "8.0", 0, "CSE,IT", "2026-2027",
                "Proficiency in one modern language (Java, C++, Python or C#) and system problem solving.");

        PlacementDrive d3 = createDrive(infosys, null, officerUser,
                "Infosys Specialist Programmer Drive", "Specialist Programmer",
                "Join the Infosys Digital Specialist team working on microservices, DevOps automation, cloud modernization and AI engineering engagements.",
                "Full-Time", "Hyderabad / Mysuru", "8.00", "2026-2027",
                LocalDate.now().plusDays(18), LocalDate.now().plusDays(10), 150, DriveStatus.OPEN,
                "65.0", "65.0", "6.5", 0, "ALL", "2026-2027",
                "Open to all branches with coding aptitude and database fundamentals.");

        PlacementDrive d4 = createDrive(deloitte, mba, officerUser,
                "Deloitte Risk & Analytics Analyst", "Business Technology Analyst",
                "Advise Fortune 500 leadership on analytics strategy, ERP modernization, cloud governance and financial technology transformation.",
                "Full-Time", "Mumbai / Gurugram", "11.50", "2026-2027",
                LocalDate.now().plusDays(25), LocalDate.now().plusDays(15), 100, DriveStatus.OPEN,
                "70.0", "70.0", "7.0", 0, "CSE,IT,MBA", "2026-2027",
                "Strong analytical, communication, SQL and presentation skills.");

        PlacementDrive d5 = createDrive(qualcomm, ece, officerUser,
                "Qualcomm Embedded Systems Hiring", "Associate Engineer - Embedded",
                "Work on next-generation Snapdragon firmware, 5G modem validation, wireless drivers and low-power embedded architecture.",
                "Full-Time", "Bengaluru / Chennai", "18.50", "2026-2027",
                LocalDate.now().plusDays(30), LocalDate.now().plusDays(20), 60, DriveStatus.UPCOMING,
                "75.0", "75.0", "7.5", 0, "ECE,CSE", "2026-2027",
                "Hands-on experience with C/C++, microcontrollers or computer networks.");

        PlacementDrive d6 = createDrive(amazon, cse, officerUser,
                "Amazon Early Career SDE Drive", "SDE-1",
                "Early talent hiring drive completed for Semester 1. Selected candidates receive full-time offers with relocation and stock vesting.",
                "Full-Time", "Bengaluru, India", "24.00", "2026-2027",
                LocalDate.now().minusDays(20), LocalDate.now().minusDays(30), 100, DriveStatus.COMPLETED,
                "75.0", "75.0", "7.5", 0, "CSE,IT", "2026-2027",
                "Completed drive for 2026-2027 cohort.");

        // 7. Applications across all statuses
        Application a1 = createApplication(d1, s1, ApplicationStatus.SHORTLISTED,
                "Strong Spring Boot and MySQL project portfolio; eager to contribute to TCS Digital.",
                "Shortlisted after aptitude screening.");

        Application a2 = createApplication(d2, s1, ApplicationStatus.INTERVIEW_SCHEDULED,
                "Built distributed REST services in Java and solved 400+ algorithmic problems.",
                "Cleared online coding round with 94%.");

        Application a3 = createApplication(d6, s2, ApplicationStatus.SELECTED,
                "Passionate about cloud scalability and ML systems.",
                "Excellent performance across all 3 technical rounds.");

        Application a4 = createApplication(d1, s3, ApplicationStatus.SELECTED,
                "Experienced in enterprise Java and responsive web development.",
                "Strong practical engineering skills.");

        Application a5 = createApplication(d4, s6, ApplicationStatus.SELECTED,
                "Specialization in financial modeling and BI analytics.",
                "Top case-study presentation.");

        Application a6 = createApplication(d3, s4, ApplicationStatus.UNDER_REVIEW,
                "Strong programming fundamentals alongside ECE core.",
                "Profile currently being evaluated by hiring panel.");

        Application a7 = createApplication(d1, s7, ApplicationStatus.APPLIED,
                "Interested in full-stack Java engineering roles.",
                null);

        // 8. Interviews
        createInterview(a2, "Technical Round 1 - DSA & System Design", InterviewRoundType.TECHNICAL,
                LocalDateTime.now().plusDays(3).withHour(11).withMinute(0),
                InterviewMode.ONLINE, "https://teams.microsoft.com/l/meetup-join/campus-demo",
                "Priya Menon & Karthik Rao", InterviewResult.PENDING, null);

        createInterview(a1, "Aptitude & Coding Assessment", InterviewRoundType.APTITUDE,
                LocalDateTime.now().plusDays(5).withHour(10).withMinute(30),
                InterviewMode.OFFLINE, "Placement Seminar Hall B, Academic Block 2",
                "TCS Campus Panel", InterviewResult.PENDING, null);

        createInterview(a3, "Final Bar Raiser & HR Round", InterviewRoundType.HR,
                LocalDateTime.now().minusDays(14).withHour(15).withMinute(0),
                InterviewMode.ONLINE, "https://chime.aws/amazon-campus-final",
                "Amazon Hiring Committee", InterviewResult.PASSED, "Strong leadership principles demonstrated.");

        // 9. Placement Results
        createResult(a3, ResultStatus.SELECTED, "24.00", "AMZ-2026-IND-0412",
                LocalDate.now().plusMonths(6), "Full-time SDE-1 offer accepted by candidate.");
        createResult(a4, ResultStatus.SELECTED, "9.50", "TCS-DIG-2026-1187",
                LocalDate.now().plusMonths(5), "TCS Digital Ninja-Plus offer issued.");
        createResult(a5, ResultStatus.SELECTED, "11.50", "DEL-BTA-2026-0834",
                LocalDate.now().plusMonths(4), "Business Technology Analyst offer declared.");

        // 10. Notifications
        notificationRepository.save(new Notification(
                s1.getUser(), "STUDENT", "Interview Scheduled: Microsoft India",
                "Your Technical Round 1 is scheduled in 3 days at 11:00 AM via Microsoft Teams. Join 10 minutes early.",
                NotificationType.INTERVIEW, d2
        ));
        notificationRepository.save(new Notification(
                s1.getUser(), "STUDENT", "Shortlisted for TCS Digital!",
                "Congratulations! You have been shortlisted for the TCS Digital aptitude and coding assessment.",
                NotificationType.SHORTLIST, d1
        ));
        notificationRepository.save(new Notification(
                adminUser, "ADMIN", "Recruiter Approval Required",
                "Siddharth Joshi from Qualcomm has registered as a recruiter and is awaiting admin approval.",
                NotificationType.SYSTEM, null
        ));
        notificationRepository.save(new Notification(
                officerUser, "OFFICER", "2 Student Profiles Pending Verification",
                "Aditya Nair (ME2026008) and Neha Kapoor (IT2026019) require academic verification.",
                NotificationType.SYSTEM, null
        ));
        notificationRepository.save(new Notification(
                null, "ALL", "Placement Season 2026-2027 Now Open!",
                "Welcome to the 2026-2027 campus recruitment season. Please keep your academic profile and PDF resume updated before applying to drives.",
                NotificationType.ANNOUNCEMENT, null
        ));

        log.info("Seed data completed successfully.");
    }

    private Student createStudent(String username, String email, String rawPass,
                                  String fullName, String phone, Department dept,
                                  String roll, String course, String year,
                                  String tenth, String twelfth, String cgpa, int backlogs,
                                  String skills, boolean verified, PlacementStatus status) {
        User u = userRepository.save(new User(username, email, passwordEncoder.encode(rawPass),
                Role.STUDENT, fullName, phone));
        Student s = new Student();
        s.setUser(u);
        s.setDepartment(dept);
        s.setRollNumber(roll);
        s.setCourse(course);
        s.setAcademicYear(year);
        s.setTenthPercentage(new BigDecimal(tenth));
        s.setTwelfthPercentage(new BigDecimal(twelfth));
        s.setCgpa(new BigDecimal(cgpa));
        s.setActiveBacklogs(backlogs);
        s.setSkills(skills);
        s.setVerified(verified);
        s.setApprovalStatus(verified ? ApprovalStatus.APPROVED : ApprovalStatus.PENDING);
        s.setPlacementStatus(status);
        s.setAddress("University Campus Hostel, Academic City");
        return studentRepository.save(s);
    }

    private PlacementDrive createDrive(Company company, Department dept, User creator,
                                       String title, String role, String desc, String jobType,
                                       String location, String pkg, String year,
                                       LocalDate driveDate, LocalDate deadline, int maxApplicants,
                                       DriveStatus status, String min10, String min12, String minCgpa,
                                       int maxBacklogs, String allowedDepts, String allowedYears,
                                       String addReq) {
        PlacementDrive d = new PlacementDrive();
        d.setCompany(company);
        d.setDepartment(dept);
        d.setCreatedBy(creator);
        d.setTitle(title);
        d.setJobRole(role);
        d.setJobDescription(desc);
        d.setJobType(jobType);
        d.setLocation(location);
        d.setSalaryPackage(new BigDecimal(pkg));
        d.setAcademicYear(year);
        d.setDriveDate(driveDate);
        d.setApplicationDeadline(deadline);
        d.setMaxApplicants(maxApplicants);
        d.setStatus(status);
        d = driveRepository.save(d);

        EligibilityCriteria c = new EligibilityCriteria();
        c.setDrive(d);
        c.setMinTenthPercentage(new BigDecimal(min10));
        c.setMinTwelfthPercentage(new BigDecimal(min12));
        c.setMinCgpa(new BigDecimal(minCgpa));
        c.setMaxBacklogs(maxBacklogs);
        c.setAllowedDepartments(allowedDepts);
        c.setAllowedYears(allowedYears);
        c.setAdditionalRequirements(addReq);
        criteriaRepository.save(c);
        d.setEligibilityCriteria(c);
        return d;
    }

    private Application createApplication(PlacementDrive drive, Student student,
                                          ApplicationStatus status, String coverNote, String remarks) {
        Application a = new Application();
        a.setDrive(drive);
        a.setStudent(student);
        a.setStatus(status);
        a.setEligibilityPassed(true);
        a.setEligibilityRemarks("You meet all eligibility criteria for this placement drive.");
        a.setCoverNote(coverNote);
        a.setRecruiterRemarks(remarks);
        return applicationRepository.save(a);
    }

    private void createInterview(Application app, String roundName, InterviewRoundType type,
                                 LocalDateTime scheduledAt, InterviewMode mode, String venue,
                                 String interviewer, InterviewResult result, String feedback) {
        Interview i = new Interview();
        i.setApplication(app);
        i.setRoundName(roundName);
        i.setRoundType(type);
        i.setScheduledAt(scheduledAt);
        i.setMode(mode);
        i.setVenueOrLink(venue);
        i.setInterviewerName(interviewer);
        i.setResult(result);
        i.setFeedback(feedback);
        interviewRepository.save(i);
    }

    private void createResult(Application app, ResultStatus status, String pkg,
                              String offerRef, LocalDate joiningDate, String remarks) {
        PlacementResult r = new PlacementResult();
        r.setApplication(app);
        r.setStudent(app.getStudent());
        r.setDrive(app.getDrive());
        r.setCompany(app.getDrive().getCompany());
        r.setResultStatus(status);
        r.setOfferedPackage(new BigDecimal(pkg));
        r.setOfferLetterRef(offerRef);
        r.setJoiningDate(joiningDate);
        r.setRemarks(remarks);
        resultRepository.save(r);
    }
}
