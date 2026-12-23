package com.example.campusplacement.controller;

import com.example.campusplacement.entity.*;
import com.example.campusplacement.repository.*;
import com.example.campusplacement.service.AnalyticsService;
import com.example.campusplacement.service.NotificationService;
import com.example.campusplacement.service.ResumeService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
public class SharedController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final RecruiterRepository recruiterRepository;
    private final ApplicationRepository applicationRepository;
    private final ResumeService resumeService;
    private final NotificationService notificationService;
    private final AnalyticsService analyticsService;
    private final PlacementResultRepository resultRepository;
    private final DepartmentRepository departmentRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;

    public SharedController(UserRepository userRepository,
                            StudentRepository studentRepository,
                            RecruiterRepository recruiterRepository,
                            ApplicationRepository applicationRepository,
                            ResumeService resumeService,
                            NotificationService notificationService,
                            AnalyticsService analyticsService,
                            PlacementResultRepository resultRepository,
                            DepartmentRepository departmentRepository,
                            CompanyRepository companyRepository,
                            PlacementDriveRepository driveRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.recruiterRepository = recruiterRepository;
        this.applicationRepository = applicationRepository;
        this.resumeService = resumeService;
        this.notificationService = notificationService;
        this.analyticsService = analyticsService;
        this.resultRepository = resultRepository;
        this.departmentRepository = departmentRepository;
        this.companyRepository = companyRepository;
        this.driveRepository = driveRepository;
    }

    @GetMapping("/resumes/{id}/download")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id, Authentication auth) throws Exception {
        return serveResume(id, auth, "attachment");
    }

    @GetMapping("/resumes/{id}/view")
    public ResponseEntity<Resource> viewResume(@PathVariable Long id, Authentication auth) throws Exception {
        return serveResume(id, auth, "inline");
    }

    private ResponseEntity<Resource> serveResume(Long id, Authentication auth, String disposition) throws Exception {
        User currentUser = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new SecurityException("Authentication required."));
        Resume resume = resumeService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Resume not found."));

        // Students can only access their own resume; Recruiters can access resumes of applicants to their company;
        // Placement Officers and Admins can review all resumes.
        if (currentUser.getRole() == Role.STUDENT) {
            Student student = studentRepository.findByUser(currentUser)
                    .orElseThrow(() -> new SecurityException("Student profile not found."));
            if (!resume.getStudent().getId().equals(student.getId())) {
                throw new SecurityException("You are not authorized to access another student's resume.");
            }
        } else if (currentUser.getRole() == Role.RECRUITER) {
            Recruiter recruiter = recruiterRepository.findByUser(currentUser)
                    .orElseThrow(() -> new SecurityException("Recruiter profile not found."));
            Long companyId = recruiter.getCompany().getId();
            boolean appliedToCompany = applicationRepository.findByStudentIdOrderByAppliedAtDesc(resume.getStudent().getId())
                    .stream()
                    .anyMatch(a -> a.getDrive().getCompany().getId().equals(companyId));
            if (!appliedToCompany) {
                throw new SecurityException("You can only access resumes of candidates who applied to your company.");
            }
        }

        Resource resource = resumeService.loadAsResource(resume);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=\"" + resume.getFileName().replace("\"", "") + "\"")
                .body(resource);
    }

    @GetMapping("/notifications")
    public String notifications(Authentication auth, Model model) {
        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalStateException("User not found."));
        model.addAttribute("notifications", notificationService.getNotificationsForUser(user));
        model.addAttribute("activeMenu", "notifications");
        return "notifications";
    }

    @PostMapping("/notifications/{id}/read")
    public String markRead(@PathVariable Long id, Authentication auth,
                           @RequestHeader(value = "Referer", required = false) String referer) {
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        if (user != null) {
            notificationService.markAsRead(id, user);
        }
        return "redirect:" + (referer != null ? referer : "/notifications");
    }

    @PostMapping("/notifications/read-all")
    public String markAllRead(Authentication auth, RedirectAttributes ra,
                              @RequestHeader(value = "Referer", required = false) String referer) {
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        if (user != null) {
            notificationService.markAllAsRead(user);
            ra.addFlashAttribute("successMessage", "All notifications marked as read.");
        }
        return "redirect:" + (referer != null ? referer : "/notifications");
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

    @GetMapping("/reports/export")
    public ResponseEntity<byte[]> exportCsv(@RequestParam(required = false) String year,
                                            @RequestParam(required = false) Long departmentId,
                                            @RequestParam(required = false) Long companyId,
                                            @RequestParam(required = false) ResultStatus status) {
        List<PlacementResult> results = resultRepository.filterResults(year, departmentId, companyId, status);
        StringBuilder csv = new StringBuilder();
        csv.append("Roll Number,Student Name,Department,Academic Year,Company,Job Role,Status,Package (LPA),Offer Ref,Declared Date\n");
        for (PlacementResult r : results) {
            csv.append(csvEscape(r.getStudent().getRollNumber())).append(',')
               .append(csvEscape(r.getStudent().getUser().getFullName())).append(',')
               .append(csvEscape(r.getStudent().getDepartment().getCode())).append(',')
               .append(csvEscape(r.getDrive().getAcademicYear())).append(',')
               .append(csvEscape(r.getCompany().getName())).append(',')
               .append(csvEscape(r.getDrive().getJobRole())).append(',')
               .append(csvEscape(r.getResultStatus().name())).append(',')
               .append(r.getOfferedPackage() != null ? r.getOfferedPackage() : "").append(',')
               .append(csvEscape(r.getOfferLetterRef())).append(',')
               .append(r.getDeclaredAt() != null ? r.getDeclaredAt().toLocalDate() : "").append('\n');
        }
        byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"placement-report.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(bytes);
    }

    private String csvEscape(String value) {
        if (value == null) return "";
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
