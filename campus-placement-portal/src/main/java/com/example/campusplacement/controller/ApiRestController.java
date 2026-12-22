package com.example.campusplacement.controller;

import com.example.campusplacement.dto.AnalyticsSummaryDTO;
import com.example.campusplacement.dto.EligibilityCheckResultDTO;
import com.example.campusplacement.entity.*;
import com.example.campusplacement.repository.*;
import com.example.campusplacement.service.AnalyticsService;
import com.example.campusplacement.service.EligibilityService;
import com.example.campusplacement.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiRestController {

    private final PlacementDriveRepository driveRepository;
    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final EligibilityService eligibilityService;
    private final AnalyticsService analyticsService;
    private final NotificationService notificationService;

    public ApiRestController(PlacementDriveRepository driveRepository,
                             CompanyRepository companyRepository,
                             StudentRepository studentRepository,
                             UserRepository userRepository,
                             EligibilityService eligibilityService,
                             AnalyticsService analyticsService,
                             NotificationService notificationService) {
        this.driveRepository = driveRepository;
        this.companyRepository = companyRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.eligibilityService = eligibilityService;
        this.analyticsService = analyticsService;
        this.notificationService = notificationService;
    }

    @GetMapping("/public/summary")
    public ResponseEntity<AnalyticsSummaryDTO> publicSummary() {
        return ResponseEntity.ok(analyticsService.buildSummary());
    }

    @GetMapping("/analytics/summary")
    public ResponseEntity<AnalyticsSummaryDTO> analyticsSummary() {
        return ResponseEntity.ok(analyticsService.buildSummary());
    }

    @GetMapping("/drives")
    public ResponseEntity<List<Map<String, Object>>> searchDrives(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minPackage,
            @RequestParam(required = false) DriveStatus status,
            @RequestParam(required = false) Long companyId) {
        List<PlacementDrive> drives = driveRepository.searchDrives(keyword, minPackage, status, companyId);
        List<Map<String, Object>> payload = drives.stream().map(this::toDriveMap).toList();
        return ResponseEntity.ok(payload);
    }

    @GetMapping("/drives/{id}")
    public ResponseEntity<Map<String, Object>> getDrive(@PathVariable Long id) {
        return driveRepository.findById(id)
                .map(d -> ResponseEntity.ok(toDriveMap(d)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/drives/{id}/eligibility")
    public ResponseEntity<EligibilityCheckResultDTO> checkEligibility(@PathVariable Long id, Authentication auth) {
        PlacementDrive drive = driveRepository.findById(id).orElse(null);
        if (drive == null) return ResponseEntity.notFound().build();

        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        if (user == null || user.getRole() != Role.STUDENT) {
            return ResponseEntity.badRequest().build();
        }
        Student student = studentRepository.findByUser(user).orElse(null);
        if (student == null) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(eligibilityService.checkEligibility(student, drive));
    }

    @GetMapping("/companies")
    public ResponseEntity<List<Company>> companies() {
        return ResponseEntity.ok(companyRepository.findAllByOrderByNameAsc());
    }

    @GetMapping("/notifications/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount(Authentication auth) {
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        long count = user != null ? notificationService.countUnreadForUser(user) : 0L;
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }

    @PostMapping("/notifications/{id}/read")
    public ResponseEntity<Map<String, String>> markNotificationRead(@PathVariable Long id, Authentication auth) {
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        if (user != null) {
            notificationService.markAsRead(id, user);
        }
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    private Map<String, Object> toDriveMap(PlacementDrive d) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", d.getId());
        map.put("title", d.getTitle());
        map.put("company", d.getCompany().getName());
        map.put("jobRole", d.getJobRole());
        map.put("jobType", d.getJobType());
        map.put("location", d.getLocation());
        map.put("salaryPackage", d.getSalaryPackage());
        map.put("driveDate", d.getDriveDate());
        map.put("applicationDeadline", d.getApplicationDeadline());
        map.put("status", d.getStatus().name());
        if (d.getEligibilityCriteria() != null) {
            map.put("minCgpa", d.getEligibilityCriteria().getMinCgpa());
            map.put("maxBacklogs", d.getEligibilityCriteria().getMaxBacklogs());
            map.put("allowedDepartments", d.getEligibilityCriteria().getAllowedDepartments());
        }
        return map;
    }
}
