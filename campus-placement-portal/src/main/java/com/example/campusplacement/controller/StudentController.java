package com.example.campusplacement.controller;

import com.example.campusplacement.dto.EligibilityCheckResultDTO;
import com.example.campusplacement.dto.StudentProfileDTO;
import com.example.campusplacement.entity.*;
import com.example.campusplacement.repository.*;
import com.example.campusplacement.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final PlacementDriveRepository driveRepository;
    private final CompanyRepository companyRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final PlacementResultRepository resultRepository;
    private final ResumeService resumeService;
    private final EligibilityService eligibilityService;
    private final PlacementService placementService;
    private final NotificationService notificationService;

    public StudentController(UserRepository userRepository,
                             StudentRepository studentRepository,
                             DepartmentRepository departmentRepository,
                             PlacementDriveRepository driveRepository,
                             CompanyRepository companyRepository,
                             ApplicationRepository applicationRepository,
                             InterviewRepository interviewRepository,
                             PlacementResultRepository resultRepository,
                             ResumeService resumeService,
                             EligibilityService eligibilityService,
                             PlacementService placementService,
                             NotificationService notificationService) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.driveRepository = driveRepository;
        this.companyRepository = companyRepository;
        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
        this.resultRepository = resultRepository;
        this.resumeService = resumeService;
        this.eligibilityService = eligibilityService;
        this.placementService = placementService;
        this.notificationService = notificationService;
    }

    private Student getStudent(Authentication auth) {
        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
        return studentRepository.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("Student profile not found."));
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        Student student = getStudent(auth);
        List<PlacementDrive> openDrives = driveRepository.findByStatusOrderByDriveDateAsc(DriveStatus.OPEN);
        long eligibleCount = openDrives.stream()
                .filter(d -> eligibilityService.checkEligibility(student, d).isEligible())
                .count();
        List<Application> myApplications = applicationRepository.findByStudentIdOrderByAppliedAtDesc(student.getId());
        long shortlistedCount = myApplications.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.SHORTLISTED
                        || a.getStatus() == ApplicationStatus.INTERVIEW_SCHEDULED
                        || a.getStatus() == ApplicationStatus.SELECTED)
                .count();
        List<Interview> myInterviews = interviewRepository.findByApplicationStudentIdOrderByScheduledAtAsc(student.getId());
        List<PlacementResult> myResults = resultRepository.findByStudentIdOrderByDeclaredAtDesc(student.getId());
        List<Notification> recentNotes = notificationService.getNotificationsForUser(student.getUser());

        model.addAttribute("student", student);
        model.addAttribute("openDrivesCount", openDrives.size());
        model.addAttribute("eligibleCount", eligibleCount);
        model.addAttribute("applicationCount", myApplications.size());
        model.addAttribute("shortlistedCount", shortlistedCount);
        model.addAttribute("latestResume", resumeService.getLatestResume(student.getId()).orElse(null));
        model.addAttribute("applications", myApplications.stream().limit(5).toList());
        model.addAttribute("interviews", myInterviews.stream().limit(4).toList());
        model.addAttribute("results", myResults);
        model.addAttribute("notifications", recentNotes.stream().limit(5).toList());
        model.addAttribute("openDrives", openDrives.stream().limit(4).toList());
        model.addAttribute("activeMenu", "dashboard");
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        Student student = getStudent(auth);
        StudentProfileDTO dto = new StudentProfileDTO();
        dto.setFullName(student.getUser().getFullName());
        dto.setPhone(student.getUser().getPhone());
        dto.setDepartmentId(student.getDepartment().getId());
        dto.setCourse(student.getCourse());
        dto.setAcademicYear(student.getAcademicYear());
        dto.setTenthPercentage(student.getTenthPercentage());
        dto.setTwelfthPercentage(student.getTwelfthPercentage());
        dto.setCgpa(student.getCgpa());
        dto.setActiveBacklogs(student.getActiveBacklogs());
        dto.setSkills(student.getSkills());
        dto.setAddress(student.getAddress());
        dto.setDateOfBirth(student.getDateOfBirth());
        dto.setGender(student.getGender());
        dto.setLinkedinUrl(student.getLinkedinUrl());
        dto.setGithubUrl(student.getGithubUrl());

        model.addAttribute("student", student);
        model.addAttribute("profileForm", dto);
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("resumes", resumeService.getStudentResumes(student.getId()));
        model.addAttribute("activeMenu", "profile");
        return "student/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(Authentication auth,
                                @Valid @ModelAttribute("profileForm") StudentProfileDTO dto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Student student = getStudent(auth);
        if (bindingResult.hasErrors()) {
            model.addAttribute("student", student);
            model.addAttribute("departments", departmentRepository.findAll());
            model.addAttribute("resumes", resumeService.getStudentResumes(student.getId()));
            model.addAttribute("activeMenu", "profile");
            return "student/profile";
        }
        placementService.updateStudentProfile(student, dto);
        redirectAttributes.addFlashAttribute("successMessage", "Profile and academic details updated successfully.");
        return "redirect:/student/profile";
    }

    @PostMapping("/resume/upload")
    public String uploadResume(Authentication auth,
                               @RequestParam("file") MultipartFile file,
                               RedirectAttributes redirectAttributes) {
        Student student = getStudent(auth);
        try {
            resumeService.storeResume(student, file);
            redirectAttributes.addFlashAttribute("successMessage", "Resume uploaded successfully!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/profile";
    }

    @PostMapping("/resume/{id}/delete")
    public String deleteResume(Authentication auth,
                               @PathVariable Long id,
                               RedirectAttributes redirectAttributes) {
        Student student = getStudent(auth);
        try {
            resumeService.deleteResume(id, student);
            redirectAttributes.addFlashAttribute("successMessage", "Resume deleted.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/profile";
    }

    @GetMapping("/drives")
    public String browseDrives(Authentication auth,
                               @RequestParam(required = false) String keyword,
                               @RequestParam(required = false) BigDecimal minPackage,
                               @RequestParam(defaultValue = "false") boolean eligibleOnly,
                               Model model) {
        Student student = getStudent(auth);
        List<PlacementDrive> drives = driveRepository.searchDrives(keyword, minPackage, DriveStatus.OPEN, null);

        Map<Long, EligibilityCheckResultDTO> eligibilityMap = new HashMap<>();
        Set<Long> appliedDriveIds = new HashSet<>();
        for (PlacementDrive d : drives) {
            eligibilityMap.put(d.getId(), eligibilityService.checkEligibility(student, d));
        }
        for (Application a : applicationRepository.findByStudentIdOrderByAppliedAtDesc(student.getId())) {
            appliedDriveIds.add(a.getDrive().getId());
        }
        if (eligibleOnly) {
            drives = drives.stream().filter(d -> eligibilityMap.get(d.getId()).isEligible()).toList();
        }

        model.addAttribute("student", student);
        model.addAttribute("drives", drives);
        model.addAttribute("eligibilityMap", eligibilityMap);
        model.addAttribute("appliedDriveIds", appliedDriveIds);
        model.addAttribute("companies", companyRepository.findAllByOrderByNameAsc());
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPackage", minPackage);
        model.addAttribute("eligibleOnly", eligibleOnly);
        model.addAttribute("activeMenu", "drives");
        return "student/drives";
    }

    @PostMapping("/drives/{driveId}/apply")
    public String applyForDrive(Authentication auth,
                                @PathVariable Long driveId,
                                @RequestParam(required = false) String coverNote,
                                RedirectAttributes redirectAttributes) {
        Student student = getStudent(auth);
        try {
            placementService.applyForDrive(student, driveId, coverNote);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Application submitted successfully! Track your progress in Applications.");
            return "redirect:/student/applications";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/drives/" + driveId;
        }
    }

    @GetMapping("/applications")
    public String applications(Authentication auth, Model model) {
        Student student = getStudent(auth);
        model.addAttribute("student", student);
        model.addAttribute("applications", applicationRepository.findByStudentIdOrderByAppliedAtDesc(student.getId()));
        model.addAttribute("activeMenu", "applications");
        return "student/applications";
    }

    @GetMapping("/interviews")
    public String interviews(Authentication auth, Model model) {
        Student student = getStudent(auth);
        List<Application> shortlisted = applicationRepository.findByStudentIdOrderByAppliedAtDesc(student.getId()).stream()
                .filter(a -> a.getStatus() == ApplicationStatus.SHORTLISTED
                        || a.getStatus() == ApplicationStatus.INTERVIEW_SCHEDULED
                        || a.getStatus() == ApplicationStatus.SELECTED)
                .toList();
        model.addAttribute("student", student);
        model.addAttribute("interviews", interviewRepository.findByApplicationStudentIdOrderByScheduledAtAsc(student.getId()));
        model.addAttribute("shortlistedApplications", shortlisted);
        model.addAttribute("activeMenu", "interviews");
        return "student/interviews";
    }

    @GetMapping("/history")
    public String history(Authentication auth, Model model) {
        Student student = getStudent(auth);
        model.addAttribute("student", student);
        model.addAttribute("results", resultRepository.findByStudentIdOrderByDeclaredAtDesc(student.getId()));
        model.addAttribute("applications", applicationRepository.findByStudentIdOrderByAppliedAtDesc(student.getId()));
        model.addAttribute("activeMenu", "history");
        return "student/history";
    }

    @GetMapping("/notifications")
    public String notifications(Authentication auth, Model model) {
        Student student = getStudent(auth);
        model.addAttribute("student", student);
        model.addAttribute("notifications", notificationService.getNotificationsForUser(student.getUser()));
        model.addAttribute("activeMenu", "notifications");
        return "notifications";
    }
}
