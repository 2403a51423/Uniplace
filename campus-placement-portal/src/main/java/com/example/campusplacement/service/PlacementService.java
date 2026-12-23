package com.example.campusplacement.service;

import com.example.campusplacement.dto.*;
import com.example.campusplacement.entity.*;
import com.example.campusplacement.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PlacementService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final RecruiterRepository recruiterRepository;
    private final PlacementOfficerRepository officerRepository;
    private final PlacementDriveRepository driveRepository;
    private final EligibilityCriteriaRepository criteriaRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final PlacementResultRepository resultRepository;
    private final ResumeService resumeService;
    private final EligibilityService eligibilityService;
    private final NotificationService notificationService;
    private final PasswordEncoder passwordEncoder;

    public PlacementService(UserRepository userRepository,
                            DepartmentRepository departmentRepository,
                            StudentRepository studentRepository,
                            CompanyRepository companyRepository,
                            RecruiterRepository recruiterRepository,
                            PlacementOfficerRepository officerRepository,
                            PlacementDriveRepository driveRepository,
                            EligibilityCriteriaRepository criteriaRepository,
                            ApplicationRepository applicationRepository,
                            InterviewRepository interviewRepository,
                            PlacementResultRepository resultRepository,
                            ResumeService resumeService,
                            EligibilityService eligibilityService,
                            NotificationService notificationService,
                            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.recruiterRepository = recruiterRepository;
        this.officerRepository = officerRepository;
        this.driveRepository = driveRepository;
        this.criteriaRepository = criteriaRepository;
        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
        this.resultRepository = resultRepository;
        this.resumeService = resumeService;
        this.eligibilityService = eligibilityService;
        this.notificationService = notificationService;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------------------------------------------------------
    // Registration & Account Management
    // ---------------------------------------------------------

    @Transactional
    public Student registerStudent(StudentRegistrationDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        if (userRepository.existsByUsername(dto.getUsername().trim())) {
            throw new IllegalArgumentException("Username is already taken.");
        }
        if (userRepository.existsByEmail(dto.getEmail().trim())) {
            throw new IllegalArgumentException("Email address is already registered.");
        }
        if (studentRepository.existsByRollNumberIgnoreCase(dto.getRollNumber().trim())) {
            throw new IllegalArgumentException("Roll number is already registered.");
        }

        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new IllegalArgumentException("Selected department does not exist."));

        User user = new User(
                dto.getUsername().trim(),
                dto.getEmail().trim().toLowerCase(),
                passwordEncoder.encode(dto.getPassword()),
                Role.STUDENT,
                dto.getFullName().trim(),
                dto.getPhone().trim()
        );
        user = userRepository.save(user);

        Student student = new Student();
        student.setUser(user);
        student.setDepartment(dept);
        student.setRollNumber(dto.getRollNumber().trim().toUpperCase());
        student.setCourse(dto.getCourse().trim());
        student.setAcademicYear(dto.getAcademicYear().trim());
        student.setTenthPercentage(dto.getTenthPercentage());
        student.setTwelfthPercentage(dto.getTwelfthPercentage());
        student.setCgpa(dto.getCgpa());
        student.setActiveBacklogs(dto.getActiveBacklogs() != null ? dto.getActiveBacklogs() : 0);
        student.setVerified(false);
        student.setApprovalStatus(ApprovalStatus.PENDING);
        student.setPlacementStatus(PlacementStatus.UNPLACED);

        student = studentRepository.save(student);

        notificationService.notifyUser(
                user,
                "Welcome to Campus Placement Portal!",
                "Your student account has been created and is pending Admin approval. Please complete your academic profile and upload your PDF resume in the meantime.",
                NotificationType.SYSTEM,
                null
        );
        notificationService.notifyRole(
                Role.OFFICER,
                "New Student Registered",
                student.getUser().getFullName() + " (" + student.getRollNumber() + ", " + dept.getCode() + ") registered and is awaiting profile approval.",
                NotificationType.SYSTEM,
                null
        );
        notificationService.notifyRole(
                Role.ADMIN,
                "New Student Pending Approval",
                student.getUser().getFullName() + " (" + student.getRollNumber() + ", " + dept.getCode() + ") registered and requires approval.",
                NotificationType.SYSTEM,
                null
        );

        return student;
    }

    @Transactional
    public Recruiter registerRecruiter(RecruiterRegistrationDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        if (userRepository.existsByUsername(dto.getUsername().trim())) {
            throw new IllegalArgumentException("Username is already taken.");
        }
        if (userRepository.existsByEmail(dto.getEmail().trim())) {
            throw new IllegalArgumentException("Email address is already registered.");
        }

        Company company = companyRepository.findByNameIgnoreCase(dto.getCompanyName().trim())
                .orElseGet(() -> {
                    Company c = new Company(
                            dto.getCompanyName().trim(),
                            dto.getIndustry(),
                            dto.getWebsite(),
                            dto.getCompanyLocation(),
                            dto.getCompanyDescription(),
                            dto.getEmail().trim().toLowerCase(),
                            dto.getPhone().trim()
                    );
                    return companyRepository.save(c);
                });

        User user = new User(
                dto.getUsername().trim(),
                dto.getEmail().trim().toLowerCase(),
                passwordEncoder.encode(dto.getPassword()),
                Role.RECRUITER,
                dto.getFullName().trim(),
                dto.getPhone().trim()
        );
        user = userRepository.save(user);

        Recruiter recruiter = new Recruiter();
        recruiter.setUser(user);
        recruiter.setCompany(company);
        recruiter.setDesignation(dto.getDesignation().trim());
        recruiter.setApprovalStatus(ApprovalStatus.PENDING);
        recruiter = recruiterRepository.save(recruiter);

        notificationService.notifyRole(
                Role.ADMIN,
                "New Recruiter Registration Pending Approval",
                user.getFullName() + " from " + company.getName() + " registered and requires approval.",
                NotificationType.SYSTEM,
                null
        );

        return recruiter;
    }

    @Transactional
    public Student updateStudentProfile(Student student, StudentProfileDTO dto) {
        User user = student.getUser();
        user.setFullName(dto.getFullName().trim());
        user.setPhone(dto.getPhone());
        userRepository.save(user);

        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new IllegalArgumentException("Department not found."));
        student.setDepartment(dept);
        student.setCourse(dto.getCourse().trim());
        student.setAcademicYear(dto.getAcademicYear().trim());
        student.setTenthPercentage(dto.getTenthPercentage());
        student.setTwelfthPercentage(dto.getTwelfthPercentage());
        student.setCgpa(dto.getCgpa());
        student.setActiveBacklogs(dto.getActiveBacklogs() != null ? dto.getActiveBacklogs() : 0);
        student.setSkills(dto.getSkills());
        student.setAddress(dto.getAddress());
        student.setDateOfBirth(dto.getDateOfBirth());
        student.setGender(dto.getGender());
        student.setLinkedinUrl(dto.getLinkedinUrl());
        student.setGithubUrl(dto.getGithubUrl());

        return studentRepository.save(student);
    }

    @Transactional
    public PlacementOfficer createOfficer(String fullName, String username, String email, String phone,
                                          String password, String employeeId, String designation,
                                          String officeLocation, Long departmentId) {
        if (userRepository.existsByUsername(username.trim())) {
            throw new IllegalArgumentException("Username is already taken.");
        }
        if (userRepository.existsByEmail(email.trim())) {
            throw new IllegalArgumentException("Email is already registered.");
        }
        if (officerRepository.existsByEmployeeIdIgnoreCase(employeeId.trim())) {
            throw new IllegalArgumentException("Employee ID already exists.");
        }

        User user = new User(username.trim(), email.trim().toLowerCase(),
                passwordEncoder.encode(password), Role.OFFICER, fullName.trim(), phone);
        user = userRepository.save(user);

        PlacementOfficer officer = new PlacementOfficer();
        officer.setUser(user);
        officer.setEmployeeId(employeeId.trim().toUpperCase());
        officer.setDesignation(designation);
        officer.setOfficeLocation(officeLocation);
        if (departmentId != null) {
            departmentRepository.findById(departmentId).ifPresent(officer::setDepartment);
        }
        return officerRepository.save(officer);
    }

    @Transactional
    public void updateRecruiterApproval(Long recruiterId, ApprovalStatus status, String adminName) {
        Recruiter recruiter = recruiterRepository.findById(recruiterId)
                .orElseThrow(() -> new IllegalArgumentException("Recruiter not found."));
        recruiter.setApprovalStatus(status);
        recruiter.setApprovedBy(adminName);
        recruiter.setApprovedAt(LocalDateTime.now());
        recruiterRepository.save(recruiter);

        String message = status == ApprovalStatus.APPROVED
                ? "Your recruiter account for " + recruiter.getCompany().getName() + " has been approved! You can now post placement drives and review student applications."
                : "Your recruiter registration for " + recruiter.getCompany().getName() + " was not approved. Please contact the Placement Cell for details.";

        notificationService.notifyUser(
                recruiter.getUser(),
                "Recruiter Account " + status.name(),
                message,
                NotificationType.SYSTEM,
                null
        );
    }

    // ---------------------------------------------------------
    // Drives & Eligibility
    // ---------------------------------------------------------

    @Transactional
    public PlacementDrive saveDrive(DriveFormDTO dto, User creator) {
        PlacementDrive drive;
        boolean isNew = (dto.getId() == null);
        if (isNew) {
            drive = new PlacementDrive();
            drive.setCreatedBy(creator);
        } else {
            drive = driveRepository.findById(dto.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Placement drive not found."));
        }

        Company company = companyRepository.findById(dto.getCompanyId())
                .orElseThrow(() -> new IllegalArgumentException("Company not found."));
        drive.setCompany(company);

        if (dto.getDepartmentId() != null) {
            departmentRepository.findById(dto.getDepartmentId()).ifPresent(drive::setDepartment);
        } else {
            drive.setDepartment(null);
        }

        drive.setTitle(dto.getTitle().trim());
        drive.setJobRole(dto.getJobRole().trim());
        drive.setJobDescription(dto.getJobDescription().trim());
        drive.setJobType(dto.getJobType() != null ? dto.getJobType() : "Full-Time");
        drive.setLocation(dto.getLocation());
        drive.setSalaryPackage(dto.getSalaryPackage());
        drive.setAcademicYear(dto.getAcademicYear().trim());
        drive.setDriveDate(dto.getDriveDate());
        drive.setApplicationDeadline(dto.getApplicationDeadline());
        drive.setMaxApplicants(dto.getMaxApplicants());
        drive.setStatus(dto.getStatus() != null ? dto.getStatus() : DriveStatus.OPEN);

        drive = driveRepository.save(drive);

        EligibilityCriteria criteria = criteriaRepository.findByDriveId(drive.getId())
                .orElseGet(EligibilityCriteria::new);
        criteria.setDrive(drive);
        criteria.setMinTenthPercentage(dto.getMinTenthPercentage());
        criteria.setMinTwelfthPercentage(dto.getMinTwelfthPercentage());
        criteria.setMinCgpa(dto.getMinCgpa());
        criteria.setMaxBacklogs(dto.getMaxBacklogs());
        criteria.setAllowedDepartments(
                dto.getAllowedDepartments() == null || dto.getAllowedDepartments().isBlank()
                        ? "ALL" : dto.getAllowedDepartments().trim().toUpperCase()
        );
        criteria.setAllowedYears(
                dto.getAllowedYears() == null || dto.getAllowedYears().isBlank()
                        ? "ALL" : dto.getAllowedYears().trim()
        );
        criteria.setAdditionalRequirements(dto.getAdditionalRequirements());
        criteriaRepository.save(criteria);
        drive.setEligibilityCriteria(criteria);

        if (isNew && drive.getStatus() == DriveStatus.OPEN) {
            // Notify all eligible students automatically
            List<Student> allStudents = studentRepository.findAll();
            for (Student s : allStudents) {
                if (eligibilityService.checkEligibility(s, drive).isEligible()) {
                    notificationService.notifyUser(
                            s.getUser(),
                            "New Eligible Drive: " + company.getName() + " - " + drive.getJobRole(),
                            company.getName() + " is hiring for " + drive.getJobRole() + " (" + drive.getSalaryPackage() + " LPA). Apply before " + drive.getApplicationDeadline() + ".",
                            NotificationType.DRIVE,
                            drive
                    );
                }
            }
        }

        return drive;
    }

    public DriveFormDTO toDriveFormDTO(PlacementDrive drive) {
        DriveFormDTO dto = new DriveFormDTO();
        dto.setId(drive.getId());
        dto.setCompanyId(drive.getCompany().getId());
        dto.setDepartmentId(drive.getDepartment() != null ? drive.getDepartment().getId() : null);
        dto.setTitle(drive.getTitle());
        dto.setJobRole(drive.getJobRole());
        dto.setJobDescription(drive.getJobDescription());
        dto.setJobType(drive.getJobType());
        dto.setLocation(drive.getLocation());
        dto.setSalaryPackage(drive.getSalaryPackage());
        dto.setAcademicYear(drive.getAcademicYear());
        dto.setDriveDate(drive.getDriveDate());
        dto.setApplicationDeadline(drive.getApplicationDeadline());
        dto.setMaxApplicants(drive.getMaxApplicants());
        dto.setStatus(drive.getStatus());
        if (drive.getEligibilityCriteria() != null) {
            EligibilityCriteria c = drive.getEligibilityCriteria();
            dto.setMinTenthPercentage(c.getMinTenthPercentage());
            dto.setMinTwelfthPercentage(c.getMinTwelfthPercentage());
            dto.setMinCgpa(c.getMinCgpa());
            dto.setMaxBacklogs(c.getMaxBacklogs());
            dto.setAllowedDepartments(c.getAllowedDepartments());
            dto.setAllowedYears(c.getAllowedYears());
            dto.setAdditionalRequirements(c.getAdditionalRequirements());
        }
        return dto;
    }

    // ---------------------------------------------------------
    // Applications, Shortlisting, Interviews, Results
    // ---------------------------------------------------------

    @Transactional
    public Application applyForDrive(Student student, Long driveId, String coverNote) {
        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new IllegalArgumentException("Placement drive not found."));

        if (!drive.isAcceptingApplications()) {
            throw new IllegalStateException("This placement drive is closed for applications.");
        }
        if (student.getApprovalStatus() == ApprovalStatus.REJECTED) {
            throw new IllegalStateException("Your student registration was rejected. Please contact the Placement Cell.");
        }
        if (student.getApprovalStatus() == ApprovalStatus.PENDING) {
            throw new IllegalStateException("Your student registration is pending Admin approval. You can apply once approved.");
        }
        if (applicationRepository.existsByDriveIdAndStudentId(driveId, student.getId())) {
            throw new IllegalStateException("You have already applied for this placement drive.");
        }
        if (drive.getMaxApplicants() != null && drive.getMaxApplicants() > 0) {
            long current = applicationRepository.countByDriveId(driveId);
            if (current >= drive.getMaxApplicants()) {
                throw new IllegalStateException("Maximum applicant limit reached for this drive.");
            }
        }

        EligibilityCheckResultDTO check = eligibilityService.checkEligibility(student, drive);
        if (!check.isEligible()) {
            throw new IllegalStateException(check.getSummary());
        }

        Application application = new Application();
        application.setDrive(drive);
        application.setStudent(student);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setEligibilityPassed(check.isEligible());
        application.setEligibilityRemarks(check.getSummary());
        application.setCoverNote(coverNote);
        resumeService.getLatestResume(student.getId()).ifPresent(application::setResume);

        application = applicationRepository.save(application);

        notificationService.notifyUser(
                student.getUser(),
                "Application Submitted: " + drive.getCompany().getName(),
                "Your application for " + drive.getJobRole() + " at " + drive.getCompany().getName() + " has been submitted successfully.",
                NotificationType.DRIVE,
                drive
        );

        // Notify recruiters belonging to this company
        for (Recruiter r : recruiterRepository.findByCompanyId(drive.getCompany().getId())) {
            notificationService.notifyUser(
                    r.getUser(),
                    "New Application Received",
                    student.getUser().getFullName() + " (" + student.getDepartment().getCode() + ", CGPA " + student.getCgpa() + ") applied for " + drive.getJobRole() + ".",
                    NotificationType.DRIVE,
                    drive
            );
        }

        return application;
    }

    @Transactional
    public Application updateApplicationStatus(Long applicationId, ApplicationStatus newStatus, String remarks) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found."));

        app.setStatus(newStatus);
        if (remarks != null && !remarks.isBlank()) {
            app.setRecruiterRemarks(remarks.trim());
        }
        app = applicationRepository.save(app);

        NotificationType type = switch (newStatus) {
            case SHORTLISTED -> NotificationType.SHORTLIST;
            case INTERVIEW_SCHEDULED -> NotificationType.INTERVIEW;
            case SELECTED, REJECTED -> NotificationType.RESULT;
            default -> NotificationType.ANNOUNCEMENT;
        };

        String statusLabel = newStatus.name().replace('_', ' ');
        String msg = "Your application for " + app.getDrive().getJobRole() + " at "
                + app.getDrive().getCompany().getName() + " is now " + statusLabel + ".";
        if (remarks != null && !remarks.isBlank()) {
            msg += " Remarks: " + remarks.trim();
        }

        notificationService.notifyUser(
                app.getStudent().getUser(),
                "Application Status Updated: " + statusLabel,
                msg,
                type,
                app.getDrive()
        );

        // If marked selected via quick action, update student status
        if (newStatus == ApplicationStatus.SELECTED) {
            Student s = app.getStudent();
            s.setPlacementStatus(PlacementStatus.PLACED);
            studentRepository.save(s);
        }

        return app;
    }

    @Transactional
    public Interview scheduleInterview(InterviewFormDTO dto) {
        Application app = applicationRepository.findById(dto.getApplicationId())
                .orElseThrow(() -> new IllegalArgumentException("Application not found."));

        Interview interview = new Interview();
        interview.setApplication(app);
        interview.setRoundName(dto.getRoundName().trim());
        interview.setRoundType(dto.getRoundType());
        interview.setScheduledAt(dto.getScheduledAt());
        interview.setMode(dto.getMode());
        interview.setVenueOrLink(dto.getVenueOrLink().trim());
        interview.setInterviewerName(dto.getInterviewerName());
        interview.setResult(InterviewResult.PENDING);
        interview = interviewRepository.save(interview);

        if (app.getStatus() == ApplicationStatus.APPLIED
                || app.getStatus() == ApplicationStatus.UNDER_REVIEW
                || app.getStatus() == ApplicationStatus.SHORTLISTED) {
            app.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
            applicationRepository.save(app);
        }

        notificationService.notifyUser(
                app.getStudent().getUser(),
                "Interview Scheduled: " + app.getDrive().getCompany().getName() + " (" + dto.getRoundName() + ")",
                "You have a " + dto.getRoundType() + " round scheduled on " + dto.getScheduledAt()
                        + " (" + dto.getMode() + "). Location/Link: " + dto.getVenueOrLink(),
                NotificationType.INTERVIEW,
                app.getDrive()
        );

        return interview;
    }

    @Transactional
    public Interview updateInterviewResult(Long interviewId, InterviewResult result, String feedback) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new IllegalArgumentException("Interview not found."));
        interview.setResult(result);
        interview.setFeedback(feedback);
        interview = interviewRepository.save(interview);

        Application app = interview.getApplication();
        notificationService.notifyUser(
                app.getStudent().getUser(),
                "Interview Result Updated: " + interview.getRoundName(),
                "Your " + interview.getRoundName() + " result for " + app.getDrive().getCompany().getName()
                        + " is: " + result.name() + (feedback != null && !feedback.isBlank() ? ". Feedback: " + feedback : ""),
                NotificationType.RESULT,
                app.getDrive()
        );
        return interview;
    }

    @Transactional
    public PlacementResult declareResult(ResultFormDTO dto) {
        Application app = applicationRepository.findById(dto.getApplicationId())
                .orElseThrow(() -> new IllegalArgumentException("Application not found."));

        PlacementResult result = resultRepository.findByApplicationId(app.getId())
                .orElseGet(PlacementResult::new);
        result.setApplication(app);
        result.setStudent(app.getStudent());
        result.setDrive(app.getDrive());
        result.setCompany(app.getDrive().getCompany());
        result.setResultStatus(dto.getResultStatus());
        result.setOfferedPackage(dto.getOfferedPackage() != null ? dto.getOfferedPackage() : app.getDrive().getSalaryPackage());
        result.setOfferLetterRef(dto.getOfferLetterRef());
        result.setJoiningDate(dto.getJoiningDate());
        result.setRemarks(dto.getRemarks());
        result = resultRepository.save(result);

        if (dto.getResultStatus() == ResultStatus.SELECTED || dto.getResultStatus() == ResultStatus.OFFER_ACCEPTED) {
            app.setStatus(ApplicationStatus.SELECTED);
            Student student = app.getStudent();
            student.setPlacementStatus(PlacementStatus.PLACED);
            studentRepository.save(student);
        } else if (dto.getResultStatus() == ResultStatus.REJECTED) {
            app.setStatus(ApplicationStatus.REJECTED);
        }
        applicationRepository.save(app);

        String message = "Result declared for " + app.getDrive().getJobRole() + " at " + app.getDrive().getCompany().getName()
                + ": " + dto.getResultStatus().name().replace('_', ' ');
        if (dto.getResultStatus() == ResultStatus.SELECTED && result.getOfferedPackage() != null) {
            message += " with package " + result.getOfferedPackage() + " LPA. Congratulations!";
        }
        notificationService.notifyUser(
                app.getStudent().getUser(),
                "Placement Result Declared: " + app.getDrive().getCompany().getName(),
                message,
                NotificationType.RESULT,
                app.getDrive()
        );

        return result;
    }

    @Transactional
    public void verifyStudent(Long studentId, boolean verified) {
        updateStudentApproval(studentId, verified ? ApprovalStatus.APPROVED : ApprovalStatus.PENDING);
    }

    @Transactional
    public void updateStudentApproval(Long studentId, ApprovalStatus status) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found."));
        student.setApprovalStatus(status);
        student.setVerified(status == ApprovalStatus.APPROVED);
        studentRepository.save(student);

        String title;
        String message;
        switch (status) {
            case APPROVED -> {
                title = "Registration Approved & Profile Verified";
                message = "Congratulations! Your student account and academic profile have been approved. You can now apply for eligible placement drives.";
            }
            case REJECTED -> {
                title = "Registration Rejected";
                message = "Your student registration was rejected by the Placement Cell. Please update your academic details or contact the administrator.";
            }
            default -> {
                title = "Profile Status Set to Pending";
                message = "Your profile verification status was reset to Pending. Please contact the Placement Cell for details.";
            }
        }
        notificationService.notifyUser(student.getUser(), title, message, NotificationType.SYSTEM, null);
    }

    @Transactional
    public void deleteStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found."));
        User user = student.getUser();
        studentRepository.delete(student);
        if (user != null) {
            userRepository.delete(user);
        }
    }
}
