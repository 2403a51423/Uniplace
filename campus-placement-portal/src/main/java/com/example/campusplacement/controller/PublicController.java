package com.example.campusplacement.controller;

import com.example.campusplacement.dto.EligibilityCheckResultDTO;
import com.example.campusplacement.dto.RecruiterRegistrationDTO;
import com.example.campusplacement.dto.StudentRegistrationDTO;
import com.example.campusplacement.entity.*;
import com.example.campusplacement.repository.*;
import com.example.campusplacement.service.AnalyticsService;
import com.example.campusplacement.service.EligibilityService;
import com.example.campusplacement.service.PlacementService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;

@Controller
public class PublicController {

    private final PlacementDriveRepository driveRepository;
    private final CompanyRepository companyRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final AnalyticsService analyticsService;
    private final PlacementService placementService;
    private final EligibilityService eligibilityService;

    public PublicController(PlacementDriveRepository driveRepository,
                            CompanyRepository companyRepository,
                            DepartmentRepository departmentRepository,
                            StudentRepository studentRepository,
                            ApplicationRepository applicationRepository,
                            UserRepository userRepository,
                            AnalyticsService analyticsService,
                            PlacementService placementService,
                            EligibilityService eligibilityService) {
        this.driveRepository = driveRepository;
        this.companyRepository = companyRepository;
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.analyticsService = analyticsService;
        this.placementService = placementService;
        this.eligibilityService = eligibilityService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("stats", analyticsService.buildSummary());
        model.addAttribute("latestDrives", driveRepository.findTop6ByStatusOrderByDriveDateAsc(DriveStatus.OPEN));
        model.addAttribute("companies", companyRepository.findAllByOrderByNameAsc());
        model.addAttribute("departments", departmentRepository.findAll());
        return "index";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("stats", analyticsService.buildSummary());
        model.addAttribute("departments", departmentRepository.findAll());
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContact(@RequestParam String name,
                                @RequestParam String email,
                                @RequestParam String subject,
                                @RequestParam String message,
                                RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("successMessage",
                "Thank you, " + name + "! Your inquiry regarding \"" + subject + "\" has been received by the Placement Cell. We will respond to " + email + " shortly.");
        return "redirect:/contact";
    }

    @GetMapping("/drives")
    public String listDrives(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) BigDecimal minPackage,
                             @RequestParam(required = false) String status,
                             @RequestParam(required = false) Long companyId,
                             @RequestParam(defaultValue = "false") boolean eligibleOnly,
                             Authentication auth,
                             Model model) {
        DriveStatus driveStatus = null;
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            try {
                driveStatus = DriveStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException ignored) {}
        }

        List<PlacementDrive> drives = driveRepository.searchDrives(keyword, minPackage, driveStatus, companyId);

        Student currentStudent = getLoggedInStudent(auth);
        Map<Long, EligibilityCheckResultDTO> eligibilityMap = new HashMap<>();
        Set<Long> appliedDriveIds = new HashSet<>();

        if (currentStudent != null) {
            for (PlacementDrive d : drives) {
                eligibilityMap.put(d.getId(), eligibilityService.checkEligibility(currentStudent, d));
            }
            for (Application a : applicationRepository.findByStudentIdOrderByAppliedAtDesc(currentStudent.getId())) {
                appliedDriveIds.add(a.getDrive().getId());
            }
            if (eligibleOnly) {
                drives = drives.stream()
                        .filter(d -> eligibilityMap.get(d.getId()).isEligible())
                        .toList();
            }
        }

        model.addAttribute("drives", drives);
        model.addAttribute("companies", companyRepository.findAllByOrderByNameAsc());
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPackage", minPackage);
        model.addAttribute("statusFilter", status != null ? status : "ALL");
        model.addAttribute("companyId", companyId);
        model.addAttribute("eligibleOnly", eligibleOnly);
        model.addAttribute("currentStudent", currentStudent);
        model.addAttribute("eligibilityMap", eligibilityMap);
        model.addAttribute("appliedDriveIds", appliedDriveIds);
        return "drives";
    }

    @GetMapping("/drives/{id}")
    public String driveDetails(@PathVariable Long id, Authentication auth, Model model) {
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Placement drive not found."));
        model.addAttribute("drive", drive);
        model.addAttribute("applicantCount", applicationRepository.countByDriveId(id));

        Student currentStudent = getLoggedInStudent(auth);
        if (currentStudent != null) {
            model.addAttribute("currentStudent", currentStudent);
            model.addAttribute("eligibility", eligibilityService.checkEligibility(currentStudent, drive));
            model.addAttribute("existingApplication",
                    applicationRepository.findByDriveIdAndStudentId(id, currentStudent.getId()).orElse(null));
        }
        return "drive-details";
    }

    @GetMapping("/companies/{id}")
    public String companyDetails(@PathVariable Long id, Model model) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Company not found."));
        model.addAttribute("company", company);
        model.addAttribute("drives", driveRepository.findByCompanyIdOrderByDriveDateDesc(id));
        model.addAttribute("totalApplicants", applicationRepository.countByDriveCompanyId(id));
        return "company-details";
    }

    // ---------------------------------------------------------
    // Authentication & Role-Specific Login / Registration Pages
    // ---------------------------------------------------------

    @GetMapping("/login")
    public String loginPortalSelector() {
        return "login-select";
    }

    @GetMapping("/dashboard")
    public String redirectToRoleDashboard(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }
        return userRepository.findByUsername(auth.getName())
                .map(u -> "redirect:" + com.example.campusplacement.config.SecurityConfig.dashboardUrlForRole(u.getRole()))
                .orElse("redirect:/login");
    }

    @GetMapping("/student/login")
    public String studentLogin(Model model) {
        model.addAttribute("portalRole", "STUDENT");
        model.addAttribute("portalTitle", "Student Login");
        model.addAttribute("portalSubtitle", "Access your academic profile, eligible placement drives, resume uploads and application tracker.");
        model.addAttribute("portalIcon", "bi-mortarboard-fill");
        model.addAttribute("registerUrl", "/student/register");
        model.addAttribute("registerText", "New student? Register your account");
        return "login";
    }

    @GetMapping("/recruiter/login")
    public String recruiterLogin(Model model) {
        model.addAttribute("portalRole", "RECRUITER");
        model.addAttribute("portalTitle", "Recruiter Login");
        model.addAttribute("portalSubtitle", "Post placement drives, review eligible applications, shortlist candidates and schedule interviews.");
        model.addAttribute("portalIcon", "bi-building-fill-check");
        model.addAttribute("registerUrl", "/recruiter/register");
        model.addAttribute("registerText", "New recruiter? Register your company");
        return "login";
    }

    @GetMapping("/officer/login")
    public String officerLogin(Model model) {
        model.addAttribute("portalRole", "OFFICER");
        model.addAttribute("portalTitle", "Placement Officer Login");
        model.addAttribute("portalSubtitle", "Verify students, coordinate recruitment drives, schedule rounds and generate analytics reports.");
        model.addAttribute("portalIcon", "bi-person-badge-fill");
        return "login";
    }

    @GetMapping("/admin/login")
    public String adminLogin(Model model) {
        model.addAttribute("portalRole", "ADMIN");
        model.addAttribute("portalTitle", "Administrator Login");
        model.addAttribute("portalSubtitle", "Manage users, approve recruiters, configure departments and monitor university placement metrics.");
        model.addAttribute("portalIcon", "bi-shield-lock-fill");
        return "login";
    }

    @GetMapping("/student/register")
    public String showStudentRegister(Model model) {
        if (!model.containsAttribute("studentForm")) {
            model.addAttribute("studentForm", new StudentRegistrationDTO());
        }
        model.addAttribute("departments", departmentRepository.findAll());
        return "student-register";
    }

    @PostMapping("/student/register")
    public String registerStudent(@Valid @ModelAttribute("studentForm") StudentRegistrationDTO dto,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentRepository.findAll());
            return "student-register";
        }
        try {
            placementService.registerStudent(dto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! Please sign in with your username and password.");
            return "redirect:/student/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("departments", departmentRepository.findAll());
            return "student-register";
        }
    }

    @GetMapping("/recruiter/register")
    public String showRecruiterRegister(Model model) {
        if (!model.containsAttribute("recruiterForm")) {
            model.addAttribute("recruiterForm", new RecruiterRegistrationDTO());
        }
        return "recruiter-register";
    }

    @PostMapping("/recruiter/register")
    public String registerRecruiter(@Valid @ModelAttribute("recruiterForm") RecruiterRegistrationDTO dto,
                                    BindingResult bindingResult,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "recruiter-register";
        }
        try {
            placementService.registerRecruiter(dto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Recruiter registration submitted! Your account will be activated after Administrator approval.");
            return "redirect:/recruiter/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "recruiter-register";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("errorCode", "403");
        model.addAttribute("errorTitle", "Access Denied");
        model.addAttribute("errorMessage", "You do not have permission to view this page with your current role.");
        return "error";
    }

    private Student getLoggedInStudent(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        return userRepository.findByUsername(auth.getName())
                .filter(u -> u.getRole() == Role.STUDENT)
                .flatMap(studentRepository::findByUser)
                .orElse(null);
    }
}
