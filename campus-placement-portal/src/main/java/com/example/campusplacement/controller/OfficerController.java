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
import java.util.*;

@Controller
@RequestMapping("/officer")
public class OfficerController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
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

    public OfficerController(UserRepository userRepository,
                             StudentRepository studentRepository,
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

    private User getUser(Authentication auth) {
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", analyticsService.buildSummary());
        model.addAttribute("pendingStudents", studentRepository.findByVerified(false));
        model.addAttribute("recentDrives", driveRepository.findAllByOrderByCreatedAtDesc().stream().limit(5).toList());
        model.addAttribute("recentApplications", applicationRepository.findAllByOrderByAppliedAtDesc().stream().limit(6).toList());
        model.addAttribute("activeMenu", "dashboard");
        return "officer/dashboard";
    }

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
        model.addAttribute("basePath", "/officer");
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
        return "redirect:/officer/students";
    }

    @PostMapping("/students/{id}/verify")
    public String verifyStudent(@PathVariable Long id,
                                @RequestParam boolean verified,
                                RedirectAttributes redirectAttributes) {
        placementService.verifyStudent(id, verified);
        redirectAttributes.addFlashAttribute("successMessage",
                verified ? "Student profile verified successfully." : "Student verification revoked.");
        return "redirect:/officer/students";
    }

    @GetMapping("/companies")
    public String companies(Model model) {
        model.addAttribute("companies", companyRepository.findAllByOrderByNameAsc());
        model.addAttribute("companyForm", new Company());
        model.addAttribute("basePath", "/officer");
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
        model.addAttribute("basePath", "/officer");
        model.addAttribute("activeMenu", "companies");
        return "officer/companies";
    }

    @PostMapping("/companies")
    public String saveCompany(@ModelAttribute Company company, RedirectAttributes redirectAttributes) {
        if (company.getId() == null && companyRepository.existsByNameIgnoreCase(company.getName().trim())) {
            redirectAttributes.addFlashAttribute("errorMessage", "A company with this name already exists.");
            return "redirect:/officer/companies";
        }
        companyRepository.save(company);
        redirectAttributes.addFlashAttribute("successMessage", "Company saved successfully.");
        return "redirect:/officer/companies";
    }

    @PostMapping("/companies/{id}/delete")
    public String deleteCompany(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        companyRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Company deleted.");
        return "redirect:/officer/companies";
    }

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
        model.addAttribute("basePath", "/officer");
        model.addAttribute("activeMenu", "drives");
        return "officer/drives";
    }

    @PostMapping("/drives")
    public String saveDrive(Authentication auth,
                            @Valid @ModelAttribute("driveForm") DriveFormDTO dto,
                            RedirectAttributes redirectAttributes) {
        placementService.saveDrive(dto, getUser(auth));
        redirectAttributes.addFlashAttribute("successMessage",
                "Placement drive saved and eligible students notified.");
        return "redirect:/officer/drives";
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
        model.addAttribute("basePath", "/officer");
        model.addAttribute("activeMenu", "drives");
        return "officer/drives";
    }

    @PostMapping("/drives/{id}/delete")
    public String deleteDrive(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        driveRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Placement drive deleted.");
        return "redirect:/officer/drives";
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
        model.addAttribute("basePath", "/officer");
        model.addAttribute("activeMenu", "drives");
        return "officer/eligibility";
    }

    @GetMapping("/applications")
    public String applications(@RequestParam(required = false) Long driveId, Model model) {
        List<Application> apps = (driveId != null)
                ? applicationRepository.findByDriveIdOrderByAppliedAtDesc(driveId)
                : applicationRepository.findAllByOrderByAppliedAtDesc();
        model.addAttribute("applications", apps);
        model.addAttribute("drives", driveRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("selectedDriveId", driveId);
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("resultStatuses", ResultStatus.values());
        model.addAttribute("roundTypes", InterviewRoundType.values());
        model.addAttribute("modes", InterviewMode.values());
        model.addAttribute("basePath", "/officer");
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
        return "redirect:/officer/applications";
    }

    @GetMapping("/interviews")
    public String interviews(Model model) {
        model.addAttribute("interviews", interviewRepository.findAllByOrderByScheduledAtAsc());
        model.addAttribute("applications", applicationRepository.findAllByOrderByAppliedAtDesc());
        model.addAttribute("roundTypes", InterviewRoundType.values());
        model.addAttribute("modes", InterviewMode.values());
        model.addAttribute("interviewResults", InterviewResult.values());
        model.addAttribute("basePath", "/officer");
        model.addAttribute("activeMenu", "interviews");
        return "officer/interviews";
    }

    @PostMapping("/interviews")
    public String scheduleInterview(@Valid @ModelAttribute InterviewFormDTO dto, RedirectAttributes ra) {
        placementService.scheduleInterview(dto);
        ra.addFlashAttribute("successMessage", "Interview/Test scheduled and student notified.");
        return "redirect:/officer/interviews";
    }

    @PostMapping("/interviews/{id}/result")
    public String updateInterviewResult(@PathVariable Long id,
                                        @RequestParam InterviewResult result,
                                        @RequestParam(required = false) String feedback,
                                        RedirectAttributes ra) {
        placementService.updateInterviewResult(id, result, feedback);
        ra.addFlashAttribute("successMessage", "Interview result updated.");
        return "redirect:/officer/interviews";
    }

    @GetMapping("/results")
    public String results(Model model) {
        model.addAttribute("results", resultRepository.findAllByOrderByDeclaredAtDesc());
        model.addAttribute("applications", applicationRepository.findAllByOrderByAppliedAtDesc());
        model.addAttribute("resultStatuses", ResultStatus.values());
        model.addAttribute("basePath", "/officer");
        model.addAttribute("activeMenu", "results");
        return "officer/results";
    }

    @PostMapping("/results")
    public String declareResult(@Valid @ModelAttribute ResultFormDTO dto, RedirectAttributes ra) {
        placementService.declareResult(dto);
        ra.addFlashAttribute("successMessage", "Placement result saved and student notified.");
        return "redirect:/officer/results";
    }

    @GetMapping("/notifications")
    public String notifications(Authentication auth, Model model) {
        model.addAttribute("notifications", notificationService.getAllNotifications());
        model.addAttribute("notificationForm", new NotificationFormDTO());
        model.addAttribute("notificationTypes", NotificationType.values());
        model.addAttribute("drives", driveRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("activeMenu", "notifications");
        return "officer/notifications";
    }

    @PostMapping("/notifications")
    public String sendAnnouncement(@Valid @ModelAttribute NotificationFormDTO dto, RedirectAttributes ra) {
        PlacementDrive drive = dto.getRelatedDriveId() != null
                ? driveRepository.findById(dto.getRelatedDriveId()).orElse(null) : null;
        notificationService.broadcast(dto.getTargetRole(), dto.getTitle(), dto.getMessage(),
                dto.getNotificationType(), drive);
        ra.addFlashAttribute("successMessage", "Announcement sent to " + dto.getTargetRole() + " users.");
        return "redirect:/officer/notifications";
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
