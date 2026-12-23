package com.example.campusplacement.controller;

import com.example.campusplacement.dto.*;
import com.example.campusplacement.entity.*;
import com.example.campusplacement.repository.*;
import com.example.campusplacement.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final RecruiterRepository recruiterRepository;
    private final PlacementOfficerRepository officerRepository;
    private final DepartmentRepository departmentRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final PlacementResultRepository resultRepository;
    private final EligibilityService eligibilityService;
    private final PlacementService placementService;
    private final AnalyticsService analyticsService;
    private final NotificationService notificationService;

    public AdminController(UserRepository userRepository,
                           StudentRepository studentRepository,
                           RecruiterRepository recruiterRepository,
                           PlacementOfficerRepository officerRepository,
                           DepartmentRepository departmentRepository,
                           CompanyRepository companyRepository,
                           PlacementDriveRepository driveRepository,
                           ApplicationRepository applicationRepository,
                           InterviewRepository interviewRepository,
                           PlacementResultRepository resultRepository,
                           EligibilityService eligibilityService,
                           PlacementService placementService,
                           AnalyticsService analyticsService,
                           NotificationService notificationService) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.recruiterRepository = recruiterRepository;
        this.officerRepository = officerRepository;
        this.departmentRepository = departmentRepository;
        this.companyRepository = companyRepository;
        this.driveRepository = driveRepository;
        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
        this.resultRepository = resultRepository;
        this.eligibilityService = eligibilityService;
        this.placementService = placementService;
        this.analyticsService = analyticsService;
        this.notificationService = notificationService;
    }

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", analyticsService.buildSummary());
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("studentUsers", userRepository.countByRole(Role.STUDENT));
        model.addAttribute("recruiterUsers", userRepository.countByRole(Role.RECRUITER));
        model.addAttribute("officerUsers", userRepository.countByRole(Role.OFFICER));
        model.addAttribute("pendingRecruiters", recruiterRepository.findByApprovalStatusOrderByCreatedAtDesc(ApprovalStatus.PENDING));
        model.addAttribute("pendingStudents", studentRepository.findByApprovalStatusOrderByCreatedAtDesc(ApprovalStatus.PENDING));
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("recentUsers", userRepository.findAllByOrderByCreatedAtDesc().stream().limit(6).toList());
        model.addAttribute("recentApplications", applicationRepository.findAllByOrderByAppliedAtDesc().stream().limit(6).toList());
        model.addAttribute("upcomingInterviews", interviewRepository.findByScheduledAtAfterOrderByScheduledAtAsc(LocalDateTime.now()).stream().limit(5).toList());
        model.addAttribute("activeMenu", "dashboard");
        return "admin/dashboard";
    }

    // ---------------------------------------------------------
    // Student Management (Approve / Reject / Verify / Delete)
    // ---------------------------------------------------------

    @GetMapping("/students")
    public String students(@RequestParam(required = false) Long departmentId,
                           @RequestParam(required = false) String year,
                           @RequestParam(required = false) PlacementStatus status,
                           @RequestParam(required = false) ApprovalStatus approvalStatus,
                           Model model) {
        model.addAttribute("students", studentRepository.filterStudents(departmentId, year, status, approvalStatus));
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("years", studentRepository.findDistinctAcademicYears());
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("year", year);
        model.addAttribute("status", status);
        model.addAttribute("approvalStatus", approvalStatus);
        model.addAttribute("approvalStatuses", ApprovalStatus.values());
        model.addAttribute("basePath", "/admin");
        model.addAttribute("activeMenu", "students");
        return "officer/students";
    }

    @PostMapping("/students/{id}/approval")
    public String updateStudentApproval(@PathVariable Long id,
                                        @RequestParam ApprovalStatus approvalStatus,
                                        RedirectAttributes redirectAttributes) {
        placementService.updateStudentApproval(id, approvalStatus);
        redirectAttributes.addFlashAttribute("successMessage",
                "Student registration marked as " + approvalStatus.name() + ".");
        return "redirect:/admin/students";
    }

    @PostMapping("/students/{id}/verify")
    public String verifyStudent(@PathVariable Long id,
                                @RequestParam boolean verified,
                                RedirectAttributes redirectAttributes) {
        placementService.verifyStudent(id, verified);
        redirectAttributes.addFlashAttribute("successMessage",
                verified ? "Student registration approved & verified." : "Student verification reset to Pending.");
        return "redirect:/admin/students";
    }

    @PostMapping("/students/{id}/delete")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        placementService.deleteStudent(id);
        redirectAttributes.addFlashAttribute("successMessage", "Student record deleted.");
        return "redirect:/admin/students";
    }

    // ---------------------------------------------------------
    // Company Management (CRUD)
    // ---------------------------------------------------------

    @GetMapping("/companies")
    public String companies(Model model) {
        model.addAttribute("companies", companyRepository.findAllByOrderByNameAsc());
        model.addAttribute("companyForm", new Company());
        model.addAttribute("basePath", "/admin");
        model.addAttribute("activeMenu", "companies");
        return "officer/companies";
    }

    @GetMapping("/companies/{id}/edit")
    public String editCompany(@PathVariable Long id, Model model) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Company not found."));
        model.addAttribute("companies", companyRepository.findAllByOrderByNameAsc());
        model.addAttribute("companyForm", company);
        model.addAttribute("editing", true);
        model.addAttribute("basePath", "/admin");
        model.addAttribute("activeMenu", "companies");
        return "officer/companies";
    }

    @PostMapping("/companies")
    public String saveCompany(@ModelAttribute Company company, RedirectAttributes redirectAttributes) {
        if (company.getId() == null && companyRepository.existsByNameIgnoreCase(company.getName().trim())) {
            redirectAttributes.addFlashAttribute("errorMessage", "A company with this name already exists.");
            return "redirect:/admin/companies";
        }
        companyRepository.save(company);
        redirectAttributes.addFlashAttribute("successMessage", "Company saved successfully.");
        return "redirect:/admin/companies";
    }

    @PostMapping("/companies/{id}/delete")
    public String deleteCompany(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        companyRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Company deleted.");
        return "redirect:/admin/companies";
    }

    // ---------------------------------------------------------
    // Placement Drives & Eligibility Criteria (CRUD)
    // ---------------------------------------------------------

    @GetMapping("/drives")
    public String drives(Model model) {
        model.addAttribute("drives", driveRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("companies", companyRepository.findAllByOrderByNameAsc());
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("driveStatuses", DriveStatus.values());
        DriveFormDTO newForm = new DriveFormDTO();
        newForm.setDriveDate(LocalDate.now().plusDays(14));
        newForm.setApplicationDeadline(LocalDate.now().plusDays(7));
        model.addAttribute("driveForm", newForm);
        model.addAttribute("basePath", "/admin");
        model.addAttribute("activeMenu", "drives");
        return "officer/drives";
    }

    @PostMapping("/drives")
    public String saveDrive(Authentication auth,
                            @Valid @ModelAttribute("driveForm") DriveFormDTO dto,
                            RedirectAttributes redirectAttributes) {
        placementService.saveDrive(dto, getCurrentUser(auth));
        redirectAttributes.addFlashAttribute("successMessage",
                "Placement drive and eligibility criteria saved. Eligible students have been notified.");
        return "redirect:/admin/drives";
    }

    @GetMapping("/drives/{id}/edit")
    public String editDrive(@PathVariable Long id, Model model) {
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Drive not found."));
        model.addAttribute("drives", driveRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("companies", companyRepository.findAllByOrderByNameAsc());
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("driveStatuses", DriveStatus.values());
        model.addAttribute("driveForm", placementService.toDriveFormDTO(drive));
        model.addAttribute("editing", true);
        model.addAttribute("basePath", "/admin");
        model.addAttribute("activeMenu", "drives");
        return "officer/drives";
    }

    @PostMapping("/drives/{id}/delete")
    public String deleteDrive(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        driveRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Placement drive deleted.");
        return "redirect:/admin/drives";
    }

    @GetMapping("/drives/{id}/eligibility")
    public String driveEligibility(@PathVariable Long id, Model model) {
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Drive not found."));
        List<Student> allStudents = studentRepository.findAllByOrderByCreatedAtDesc();
        List<Map<String, Object>> eligible = new ArrayList<>();
        List<Map<String, Object>> ineligible = new ArrayList<>();

        for (Student s : allStudents) {
            EligibilityCheckResultDTO check = eligibilityService.checkEligibility(s, drive);
            Map<String, Object> row = new HashMap<>();
            row.put("student", s);
            row.put("check", check);
            if (check.isEligible()) {
                eligible.add(row);
            } else {
                ineligible.add(row);
            }
        }

        model.addAttribute("drive", drive);
        model.addAttribute("eligibleList", eligible);
        model.addAttribute("ineligibleList", ineligible);
        model.addAttribute("basePath", "/admin");
        model.addAttribute("activeMenu", "drives");
        return "officer/eligibility";
    }

    // ---------------------------------------------------------
    // Applications, Interviews, Results
    // ---------------------------------------------------------

    @GetMapping("/applications")
    public String applications(@RequestParam(required = false) Long driveId, Model model) {
        List<Application> apps = (driveId != null)
                ? applicationRepository.findByDriveIdOrderByAppliedAtDesc(driveId)
                : applicationRepository.findAllByOrderByAppliedAtDesc();
        model.addAttribute("applications", apps);
        model.addAttribute("drives", driveRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("selectedDriveId", driveId);
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("basePath", "/admin");
        model.addAttribute("activeMenu", "applications");
        return "officer/applications";
    }

    @PostMapping("/applications/{id}/status")
    public String updateApplicationStatus(@PathVariable Long id,
                                          @RequestParam ApplicationStatus status,
                                          @RequestParam(required = false) String remarks,
                                          RedirectAttributes redirectAttributes) {
        placementService.updateApplicationStatus(id, status, remarks);
        redirectAttributes.addFlashAttribute("successMessage", "Application status updated.");
        return "redirect:/admin/applications";
    }

    @GetMapping("/interviews")
    public String interviews(Model model) {
        model.addAttribute("interviews", interviewRepository.findAllByOrderByScheduledAtAsc());
        model.addAttribute("applications", applicationRepository.findAllByOrderByAppliedAtDesc());
        model.addAttribute("roundTypes", InterviewRoundType.values());
        model.addAttribute("modes", InterviewMode.values());
        model.addAttribute("interviewResults", InterviewResult.values());
        model.addAttribute("basePath", "/admin");
        model.addAttribute("activeMenu", "interviews");
        return "officer/interviews";
    }

    @PostMapping("/interviews")
    public String scheduleInterview(@Valid @ModelAttribute InterviewFormDTO dto, RedirectAttributes ra) {
        placementService.scheduleInterview(dto);
        ra.addFlashAttribute("successMessage", "Interview/Test scheduled and student notified.");
        return "redirect:/admin/interviews";
    }

    @PostMapping("/interviews/{id}/result")
    public String updateInterviewResult(@PathVariable Long id,
                                        @RequestParam InterviewResult result,
                                        @RequestParam(required = false) String feedback,
                                        RedirectAttributes ra) {
        placementService.updateInterviewResult(id, result, feedback);
        ra.addFlashAttribute("successMessage", "Interview result updated.");
        return "redirect:/admin/interviews";
    }

    @GetMapping("/results")
    public String results(Model model) {
        model.addAttribute("results", resultRepository.findAllByOrderByDeclaredAtDesc());
        model.addAttribute("applications", applicationRepository.findAllByOrderByAppliedAtDesc());
        model.addAttribute("resultStatuses", ResultStatus.values());
        model.addAttribute("basePath", "/admin");
        model.addAttribute("activeMenu", "results");
        return "officer/results";
    }

    @PostMapping("/results")
    public String declareResult(@Valid @ModelAttribute ResultFormDTO dto, RedirectAttributes ra) {
        placementService.declareResult(dto);
        ra.addFlashAttribute("successMessage", "Placement result saved and student notified.");
        return "redirect:/admin/results";
    }

    // ---------------------------------------------------------
    // Users, Recruiters, Officers, Departments, Notifications, Reports
    // ---------------------------------------------------------

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String role, Model model) {
        if (role != null && !role.isBlank() && !"ALL".equalsIgnoreCase(role)) {
            model.addAttribute("users", userRepository.findByRoleOrderByCreatedAtDesc(Role.valueOf(role.toUpperCase())));
        } else {
            model.addAttribute("users", userRepository.findAllByOrderByCreatedAtDesc());
        }
        model.addAttribute("roleFilter", role != null ? role : "ALL");
        model.addAttribute("roles", Role.values());
        model.addAttribute("activeMenu", "users");
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        if (user.getUsername().equals(auth.getName())) {
            ra.addFlashAttribute("errorMessage", "You cannot disable your own administrator account.");
            return "redirect:/admin/users";
        }
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
        ra.addFlashAttribute("successMessage",
                "User " + user.getUsername() + " has been " + (user.isEnabled() ? "enabled." : "disabled."));
        return "redirect:/admin/users";
    }

    @GetMapping("/recruiters")
    public String recruiters(Model model) {
        model.addAttribute("recruiters", recruiterRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("activeMenu", "recruiters");
        return "admin/recruiters";
    }

    @PostMapping("/recruiters/{id}/approval")
    public String updateRecruiterApproval(@PathVariable Long id,
                                          @RequestParam ApprovalStatus status,
                                          Authentication auth,
                                          RedirectAttributes ra) {
        User admin = userRepository.findByUsername(auth.getName()).orElse(null);
        String adminName = admin != null ? admin.getFullName() : auth.getName();
        placementService.updateRecruiterApproval(id, status, adminName);
        ra.addFlashAttribute("successMessage", "Recruiter registration marked as " + status.name() + ".");
        return "redirect:/admin/recruiters";
    }

    @GetMapping("/officers")
    public String officers(Model model) {
        model.addAttribute("officers", officerRepository.findAll());
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("activeMenu", "officers");
        return "admin/officers";
    }

    @PostMapping("/officers")
    public String createOfficer(@RequestParam String fullName,
                                @RequestParam String username,
                                @RequestParam String email,
                                @RequestParam String phone,
                                @RequestParam String password,
                                @RequestParam String employeeId,
                                @RequestParam String designation,
                                @RequestParam(required = false) String officeLocation,
                                @RequestParam(required = false) Long departmentId,
                                RedirectAttributes ra) {
        try {
            placementService.createOfficer(fullName, username, email, phone, password,
                    employeeId, designation, officeLocation, departmentId);
            ra.addFlashAttribute("successMessage", "Placement Officer account created successfully.");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/officers";
    }

    @GetMapping("/departments")
    public String departments(Model model) {
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("departmentForm", new Department());
        model.addAttribute("activeMenu", "departments");
        return "admin/departments";
    }

    @PostMapping("/departments")
    public String saveDepartment(@ModelAttribute Department department, RedirectAttributes ra) {
        if (department.getId() == null && departmentRepository.existsByCodeIgnoreCase(department.getCode().trim())) {
            ra.addFlashAttribute("errorMessage", "Department code already exists.");
            return "redirect:/admin/departments";
        }
        department.setCode(department.getCode().trim().toUpperCase());
        departmentRepository.save(department);
        ra.addFlashAttribute("successMessage", "Department saved successfully.");
        return "redirect:/admin/departments";
    }

    @PostMapping("/departments/{id}/delete")
    public String deleteDepartment(@PathVariable Long id, RedirectAttributes ra) {
        try {
            departmentRepository.deleteById(id);
            ra.addFlashAttribute("successMessage", "Department deleted.");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", "Cannot delete department while students or officers are assigned to it.");
        }
        return "redirect:/admin/departments";
    }

    @GetMapping("/activities")
    public String activities(Model model) {
        model.addAttribute("drives", driveRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("applications", applicationRepository.findAllByOrderByAppliedAtDesc().stream().limit(25).toList());
        model.addAttribute("results", resultRepository.findAllByOrderByDeclaredAtDesc());
        model.addAttribute("activeMenu", "activities");
        return "admin/activities";
    }

    @GetMapping("/notifications")
    public String notifications(Model model) {
        model.addAttribute("notifications", notificationService.getAllNotifications());
        model.addAttribute("notificationForm", new NotificationFormDTO());
        model.addAttribute("notificationTypes", NotificationType.values());
        model.addAttribute("drives", driveRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("activeMenu", "notifications");
        return "officer/notifications";
    }

    @PostMapping("/notifications")
    public String sendNotification(@Valid @ModelAttribute NotificationFormDTO dto, RedirectAttributes ra) {
        PlacementDrive drive = dto.getRelatedDriveId() != null
                ? driveRepository.findById(dto.getRelatedDriveId()).orElse(null) : null;
        notificationService.broadcast(dto.getTargetRole(), dto.getTitle(), dto.getMessage(),
                dto.getNotificationType(), drive);
        ra.addFlashAttribute("successMessage", "System notification sent.");
        return "redirect:/admin/notifications";
    }

    @PostMapping("/notifications/{id}/delete")
    public String deleteNotification(@PathVariable Long id, RedirectAttributes ra) {
        notificationService.deleteNotification(id);
        ra.addFlashAttribute("successMessage", "Notification deleted.");
        return "redirect:/admin/notifications";
    }

    @GetMapping("/reports")
    public String reports(@RequestParam(required = false) String year,
                          @RequestParam(required = false) Long departmentId,
                          @RequestParam(required = false) Long companyId,
                          @RequestParam(required = false) ResultStatus status,
                          Model model) {
        model.addAttribute("stats", analyticsService.buildSummary());
        model.addAttribute("results", resultRepository.filterResults(year, departmentId, companyId, status));
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("companies", companyRepository.findAllByOrderByNameAsc());
        model.addAttribute("years", driveRepository.findDistinctAcademicYears());
        model.addAttribute("resultStatuses", ResultStatus.values());
        model.addAttribute("year", year);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("companyId", companyId);
        model.addAttribute("status", status);
        model.addAttribute("activeMenu", "reports");
        return "reports";
    }
}
