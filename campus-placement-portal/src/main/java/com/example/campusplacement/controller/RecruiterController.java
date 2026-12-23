package com.example.campusplacement.controller;

import com.example.campusplacement.dto.DriveFormDTO;
import com.example.campusplacement.dto.InterviewFormDTO;
import com.example.campusplacement.dto.ResultFormDTO;
import com.example.campusplacement.entity.*;
import com.example.campusplacement.repository.*;
import com.example.campusplacement.service.NotificationService;
import com.example.campusplacement.service.PlacementService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/recruiter")
public class RecruiterController {

    private final UserRepository userRepository;
    private final RecruiterRepository recruiterRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final PlacementResultRepository resultRepository;
    private final DepartmentRepository departmentRepository;
    private final PlacementService placementService;
    private final NotificationService notificationService;

    public RecruiterController(UserRepository userRepository,
                               RecruiterRepository recruiterRepository,
                               CompanyRepository companyRepository,
                               PlacementDriveRepository driveRepository,
                               ApplicationRepository applicationRepository,
                               InterviewRepository interviewRepository,
                               PlacementResultRepository resultRepository,
                               DepartmentRepository departmentRepository,
                               PlacementService placementService,
                               NotificationService notificationService) {
        this.userRepository = userRepository;
        this.recruiterRepository = recruiterRepository;
        this.companyRepository = companyRepository;
        this.driveRepository = driveRepository;
        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
        this.resultRepository = resultRepository;
        this.departmentRepository = departmentRepository;
        this.placementService = placementService;
        this.notificationService = notificationService;
    }

    private Recruiter getRecruiter(Authentication auth) {
        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
        return recruiterRepository.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("Recruiter profile not found."));
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        Recruiter recruiter = getRecruiter(auth);
        Long companyId = recruiter.getCompany().getId();
        List<PlacementDrive> drives = driveRepository.findByCompanyIdOrderByDriveDateDesc(companyId);
        List<Application> apps = applicationRepository.findByDriveCompanyIdOrderByAppliedAtDesc(companyId);
        List<Interview> interviews = interviewRepository.findByApplicationDriveCompanyIdOrderByScheduledAtAsc(companyId);
        List<PlacementResult> results = resultRepository.findByCompanyIdOrderByDeclaredAtDesc(companyId);

        long shortlistedCount = apps.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.SHORTLISTED
                        || a.getStatus() == ApplicationStatus.INTERVIEW_SCHEDULED)
                .count();
        long selectedCount = results.stream()
                .filter(r -> r.getResultStatus() == ResultStatus.SELECTED || r.getResultStatus() == ResultStatus.OFFER_ACCEPTED)
                .count();

        model.addAttribute("recruiter", recruiter);
        model.addAttribute("company", recruiter.getCompany());
        model.addAttribute("driveCount", drives.size());
        model.addAttribute("applicationCount", apps.size());
        model.addAttribute("shortlistedCount", shortlistedCount);
        model.addAttribute("selectedCount", selectedCount);
        model.addAttribute("drives", drives.stream().limit(5).toList());
        model.addAttribute("applications", apps.stream().limit(6).toList());
        model.addAttribute("interviews", interviews.stream().limit(5).toList());
        model.addAttribute("activeMenu", "dashboard");
        return "recruiter/dashboard";
    }

    @GetMapping("/company")
    public String companyProfile(Authentication auth, Model model) {
        Recruiter recruiter = getRecruiter(auth);
        model.addAttribute("recruiter", recruiter);
        model.addAttribute("company", recruiter.getCompany());
        model.addAttribute("activeMenu", "company");
        return "recruiter/company";
    }

    @PostMapping("/company")
    public String updateCompany(Authentication auth,
                                @ModelAttribute Company form,
                                @RequestParam(required = false) String designation,
                                RedirectAttributes redirectAttributes) {
        Recruiter recruiter = getRecruiter(auth);
        Company company = recruiter.getCompany();
        company.setIndustry(form.getIndustry());
        company.setWebsite(form.getWebsite());
        company.setLocation(form.getLocation());
        company.setDescription(form.getDescription());
        company.setHrEmail(form.getHrEmail());
        company.setHrPhone(form.getHrPhone());
        companyRepository.save(company);

        if (designation != null && !designation.isBlank()) {
            recruiter.setDesignation(designation.trim());
            recruiterRepository.save(recruiter);
        }

        redirectAttributes.addFlashAttribute("successMessage", "Company profile updated successfully.");
        return "redirect:/recruiter/company";
    }

    @GetMapping("/drives")
    public String drives(Authentication auth, Model model) {
        Recruiter recruiter = getRecruiter(auth);
        model.addAttribute("recruiter", recruiter);
        model.addAttribute("drives", driveRepository.findByCompanyIdOrderByDriveDateDesc(recruiter.getCompany().getId()));
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("driveStatuses", DriveStatus.values());
        DriveFormDTO newForm = new DriveFormDTO();
        newForm.setCompanyId(recruiter.getCompany().getId());
        newForm.setDriveDate(LocalDate.now().plusDays(14));
        newForm.setApplicationDeadline(LocalDate.now().plusDays(7));
        model.addAttribute("driveForm", newForm);
        model.addAttribute("activeMenu", "drives");
        return "recruiter/drives";
    }

    @PostMapping("/drives")
    public String saveDrive(Authentication auth,
                            @Valid @ModelAttribute("driveForm") DriveFormDTO dto,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes) {
        Recruiter recruiter = getRecruiter(auth);
        if (recruiter.getApprovalStatus() != ApprovalStatus.APPROVED) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Your account is pending admin approval. You cannot post placement drives yet.");
            return "redirect:/recruiter/drives";
        }
        dto.setCompanyId(recruiter.getCompany().getId());
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill in all required drive fields correctly.");
            return "redirect:/recruiter/drives";
        }
        placementService.saveDrive(dto, recruiter.getUser());
        redirectAttributes.addFlashAttribute("successMessage",
                "Placement drive saved! Eligible students have been automatically notified.");
        return "redirect:/recruiter/drives";
    }

    @GetMapping("/drives/{id}/edit")
    public String editDrive(Authentication auth, @PathVariable Long id, Model model, RedirectAttributes ra) {
        Recruiter recruiter = getRecruiter(auth);
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Drive not found."));
        if (!drive.getCompany().getId().equals(recruiter.getCompany().getId())) {
            ra.addFlashAttribute("errorMessage", "You can only edit drives for your own company.");
            return "redirect:/recruiter/drives";
        }
        model.addAttribute("recruiter", recruiter);
        model.addAttribute("drives", driveRepository.findByCompanyIdOrderByDriveDateDesc(recruiter.getCompany().getId()));
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("driveStatuses", DriveStatus.values());
        model.addAttribute("driveForm", placementService.toDriveFormDTO(drive));
        model.addAttribute("editing", true);
        model.addAttribute("activeMenu", "drives");
        return "recruiter/drives";
    }

    @PostMapping("/drives/{id}/delete")
    public String deleteDrive(Authentication auth, @PathVariable Long id, RedirectAttributes ra) {
        Recruiter recruiter = getRecruiter(auth);
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Drive not found."));
        if (!drive.getCompany().getId().equals(recruiter.getCompany().getId())) {
            ra.addFlashAttribute("errorMessage", "You can only delete drives for your own company.");
            return "redirect:/recruiter/drives";
        }
        driveRepository.delete(drive);
        ra.addFlashAttribute("successMessage", "Placement drive deleted.");
        return "redirect:/recruiter/drives";
    }

    @GetMapping("/applications")
    public String applications(Authentication auth,
                               @RequestParam(required = false) Long driveId,
                               Model model) {
        Recruiter recruiter = getRecruiter(auth);
        Long companyId = recruiter.getCompany().getId();
        List<Application> apps = (driveId != null)
                ? applicationRepository.findByDriveIdOrderByAppliedAtDesc(driveId).stream()
                    .filter(a -> a.getDrive().getCompany().getId().equals(companyId)).toList()
                : applicationRepository.findByDriveCompanyIdOrderByAppliedAtDesc(companyId);

        model.addAttribute("recruiter", recruiter);
        model.addAttribute("applications", apps);
        model.addAttribute("drives", driveRepository.findByCompanyIdOrderByDriveDateDesc(companyId));
        model.addAttribute("selectedDriveId", driveId);
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("resultStatuses", ResultStatus.values());
        model.addAttribute("roundTypes", InterviewRoundType.values());
        model.addAttribute("modes", InterviewMode.values());
        model.addAttribute("activeMenu", "applications");
        return "recruiter/applications";
    }

    @PostMapping("/applications/{id}/status")
    public String updateStatus(Authentication auth,
                               @PathVariable Long id,
                               @RequestParam ApplicationStatus status,
                               @RequestParam(required = false) String remarks,
                               RedirectAttributes redirectAttributes) {
        Recruiter recruiter = getRecruiter(auth);
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found."));
        if (!app.getDrive().getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new SecurityException("Not authorized to update this application.");
        }
        placementService.updateApplicationStatus(id, status, remarks);
        redirectAttributes.addFlashAttribute("successMessage", "Application status updated to " + status.name().replace('_', ' ') + ".");
        return "redirect:/recruiter/applications";
    }

    @PostMapping("/interviews")
    public String scheduleInterview(Authentication auth,
                                    @Valid @ModelAttribute InterviewFormDTO dto,
                                    RedirectAttributes redirectAttributes) {
        Recruiter recruiter = getRecruiter(auth);
        Application app = applicationRepository.findById(dto.getApplicationId())
                .orElseThrow(() -> new IllegalArgumentException("Application not found."));
        if (!app.getDrive().getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new SecurityException("Not authorized to schedule interview for this application.");
        }
        placementService.scheduleInterview(dto);
        redirectAttributes.addFlashAttribute("successMessage", "Interview scheduled and candidate notified.");
        return "redirect:/recruiter/interviews";
    }

    @GetMapping("/interviews")
    public String interviews(Authentication auth, Model model) {
        Recruiter recruiter = getRecruiter(auth);
        Long companyId = recruiter.getCompany().getId();
        model.addAttribute("recruiter", recruiter);
        model.addAttribute("interviews", interviewRepository.findByApplicationDriveCompanyIdOrderByScheduledAtAsc(companyId));
        model.addAttribute("applications", applicationRepository.findByDriveCompanyIdOrderByAppliedAtDesc(companyId));
        model.addAttribute("roundTypes", InterviewRoundType.values());
        model.addAttribute("modes", InterviewMode.values());
        model.addAttribute("interviewResults", InterviewResult.values());
        model.addAttribute("activeMenu", "interviews");
        return "recruiter/interviews";
    }

    @PostMapping("/interviews/{id}/result")
    public String updateInterviewResult(Authentication auth,
                                        @PathVariable Long id,
                                        @RequestParam InterviewResult result,
                                        @RequestParam(required = false) String feedback,
                                        RedirectAttributes redirectAttributes) {
        Recruiter recruiter = getRecruiter(auth);
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Interview not found."));
        if (!interview.getApplication().getDrive().getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new SecurityException("Not authorized.");
        }
        placementService.updateInterviewResult(id, result, feedback);
        redirectAttributes.addFlashAttribute("successMessage", "Interview result updated.");
        return "redirect:/recruiter/interviews";
    }

    @PostMapping("/results")
    public String declareResult(Authentication auth,
                                @Valid @ModelAttribute ResultFormDTO dto,
                                RedirectAttributes redirectAttributes) {
        Recruiter recruiter = getRecruiter(auth);
        Application app = applicationRepository.findById(dto.getApplicationId())
                .orElseThrow(() -> new IllegalArgumentException("Application not found."));
        if (!app.getDrive().getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new SecurityException("Not authorized.");
        }
        placementService.declareResult(dto);
        redirectAttributes.addFlashAttribute("successMessage", "Selection result declared and student notified.");
        return "redirect:/recruiter/history";
    }

    @GetMapping("/history")
    public String history(Authentication auth, Model model) {
        Recruiter recruiter = getRecruiter(auth);
        Long companyId = recruiter.getCompany().getId();
        model.addAttribute("recruiter", recruiter);
        model.addAttribute("results", resultRepository.findByCompanyIdOrderByDeclaredAtDesc(companyId));
        model.addAttribute("drives", driveRepository.findByCompanyIdOrderByDriveDateDesc(companyId));
        model.addAttribute("activeMenu", "history");
        return "recruiter/history";
    }

    @GetMapping("/notifications")
    public String notifications(Authentication auth, Model model) {
        Recruiter recruiter = getRecruiter(auth);
        model.addAttribute("notifications", notificationService.getNotificationsForUser(recruiter.getUser()));
        model.addAttribute("activeMenu", "notifications");
        return "notifications";
    }
}
