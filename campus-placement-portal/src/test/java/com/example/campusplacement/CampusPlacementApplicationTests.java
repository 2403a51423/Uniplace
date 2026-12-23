package com.example.campusplacement;

import com.example.campusplacement.dto.AnalyticsSummaryDTO;
import com.example.campusplacement.dto.EligibilityCheckResultDTO;
import com.example.campusplacement.entity.ApprovalStatus;
import com.example.campusplacement.entity.PlacementDrive;
import com.example.campusplacement.entity.Student;
import com.example.campusplacement.repository.PlacementDriveRepository;
import com.example.campusplacement.repository.StudentRepository;
import com.example.campusplacement.service.AnalyticsService;
import com.example.campusplacement.service.EligibilityService;
import com.example.campusplacement.service.PlacementService;
import com.example.campusplacement.service.ResumeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CampusPlacementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PlacementDriveRepository driveRepository;

    @Autowired
    private EligibilityService eligibilityService;

    @Autowired
    private AnalyticsService analyticsService;

    @Autowired
    private PlacementService placementService;

    @Autowired
    private ResumeService resumeService;

    @Test
    void seedDataAndAnalyticsWork() {
        AnalyticsSummaryDTO summary = analyticsService.buildSummary();
        assertTrue(summary.getTotalStudents() >= 8, "Expected seeded students");
        assertTrue(summary.getTotalCompanies() >= 6, "Expected seeded companies");
        assertTrue(summary.getPlacedStudents() >= 3, "Expected placed students");
        assertTrue(summary.getPlacementPercentage() > 0.0, "Expected non-zero placement percentage");
        assertFalse(summary.getDepartmentStats().isEmpty(), "Expected department stats");
    }

    @Test
    void smartEligibilityCheckerEvaluatesCorrectly() {
        Student aarav = studentRepository.findByRollNumberIgnoreCase("CSE2026001").orElseThrow();
        Student neha = studentRepository.findByRollNumberIgnoreCase("IT2026019").orElseThrow();
        PlacementDrive msftDrive = driveRepository.findAll().stream()
                .filter(d -> d.getCompany().getName().equals("Microsoft India"))
                .findFirst().orElseThrow();

        EligibilityCheckResultDTO aaravCheck = eligibilityService.checkEligibility(aarav, msftDrive);
        assertTrue(aaravCheck.isEligible(), "Aarav (CSE, 8.92 CGPA, 0 backlogs) should be eligible for Microsoft");
        assertEquals(6, aaravCheck.getChecks().size());

        EligibilityCheckResultDTO nehaCheck = eligibilityService.checkEligibility(neha, msftDrive);
        assertFalse(nehaCheck.isEligible(), "Neha (6.20 CGPA, 2 backlogs) should NOT be eligible for Microsoft");
    }

    @Test
    void publicPagesRenderSuccessfully() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("index"));
        mockMvc.perform(get("/about")).andExpect(status().isOk()).andExpect(view().name("about"));
        mockMvc.perform(get("/contact")).andExpect(status().isOk()).andExpect(view().name("contact"));
        mockMvc.perform(get("/drives")).andExpect(status().isOk()).andExpect(view().name("drives"));
        mockMvc.perform(get("/student/login")).andExpect(status().isOk()).andExpect(view().name("login"));
        mockMvc.perform(get("/recruiter/login")).andExpect(status().isOk()).andExpect(view().name("login"));
        mockMvc.perform(get("/officer/login")).andExpect(status().isOk()).andExpect(view().name("login"));
        mockMvc.perform(get("/admin/login")).andExpect(status().isOk()).andExpect(view().name("login"));
        mockMvc.perform(get("/student/register")).andExpect(status().isOk()).andExpect(view().name("student-register"));
        mockMvc.perform(get("/recruiter/register")).andExpect(status().isOk()).andExpect(view().name("recruiter-register"));
    }

    @Test
    void protectedDashboardsRedirectAnonymousUsers() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("WWW-Authenticate"));
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("WWW-Authenticate"));
        for (String path : new String[]{"/dashboard", "/student/dashboard", "/recruiter/dashboard", "/officer/dashboard", "/admin/dashboard"}) {
            mockMvc.perform(get(path))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(header().doesNotExist("WWW-Authenticate"))
                    .andExpect(redirectedUrl("http://localhost/login"));
        }
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void dashboardRouteRedirectsToRoleDashboard() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void studentCanAccessOwnDashboardButNotAdmin() throws Exception {
        mockMvc.perform(get("/student/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/student/profile")).andExpect(status().isOk());
        mockMvc.perform(get("/student/drives")).andExpect(status().isOk());
        mockMvc.perform(get("/student/applications")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/officer/dashboard")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "recruiter", roles = {"RECRUITER"})
    void recruiterCanAccessRecruiterPages() throws Exception {
        mockMvc.perform(get("/recruiter/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/recruiter/drives")).andExpect(status().isOk());
        mockMvc.perform(get("/recruiter/applications")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "officer", roles = {"OFFICER"})
    void officerCanAccessOfficerPagesAndReports() throws Exception {
        mockMvc.perform(get("/officer/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/officer/students")).andExpect(status().isOk());
        mockMvc.perform(get("/officer/drives")).andExpect(status().isOk());
        mockMvc.perform(get("/officer/reports")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void adminCanAccessAdminPagesAndCsvExport() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/students")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/companies")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/drives")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/applications")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/interviews")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/results")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/users")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/recruiters")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/officers")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/departments")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/activities")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/notifications")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/reports")).andExpect(status().isOk());
        mockMvc.perform(get("/reports/export"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));

        // Approve & verify a pending student via Admin POST endpoint
        Student aditya = studentRepository.findByRollNumberIgnoreCase("ME2026008").orElseThrow();
        mockMvc.perform(post("/admin/students/" + aditya.getId() + "/approval")
                        .with(csrf())
                        .param("approvalStatus", "APPROVED"))
                .andExpect(status().is3xxRedirection());
        Student reloaded = studentRepository.findById(aditya.getId()).orElseThrow();
        assertEquals(ApprovalStatus.APPROVED, reloaded.getApprovalStatus());
        assertTrue(reloaded.isVerified());

        // Reset back to PENDING so other tests remain clean
        placementService.updateStudentApproval(aditya.getId(), ApprovalStatus.PENDING);
    }

    @Test
    void resumeValidationRejectsFakePdfContent() {
        Student aarav = studentRepository.findByRollNumberIgnoreCase("CSE2026001").orElseThrow();
        MockMultipartFile fakePdf = new MockMultipartFile(
                "file", "fake.pdf", "application/pdf", "Not a real PDF file".getBytes()
        );
        assertThrows(IllegalArgumentException.class, () -> resumeService.storeResume(aarav, fakePdf));
    }

    @Test
    void pendingStudentCannotApplyForDrive() {
        Student aditya = studentRepository.findByRollNumberIgnoreCase("ME2026008").orElseThrow();
        PlacementDrive openDrive = driveRepository.findAll().stream()
                .filter(d -> d.getCompany().getName().equals("Infosys"))
                .findFirst().orElseThrow();
        assertEquals(ApprovalStatus.PENDING, aditya.getApprovalStatus());
        assertThrows(IllegalStateException.class,
                () -> placementService.applyForDrive(aditya, openDrive.getId(), "Test note"));
    }

    @Test
    void offlineVendorAssetsAreServedLocally() throws Exception {
        mockMvc.perform(get("/vendor/bootstrap/css/bootstrap.min.css")).andExpect(status().isOk());
        mockMvc.perform(get("/vendor/bootstrap/js/bootstrap.bundle.min.js")).andExpect(status().isOk());
        mockMvc.perform(get("/vendor/bootstrap-icons/bootstrap-icons.min.css")).andExpect(status().isOk());
        mockMvc.perform(get("/vendor/chartjs/chart.umd.min.js")).andExpect(status().isOk());
    }

    @Test
    void publicAnalyticsApiReturnsJson() throws Exception {
        mockMvc.perform(get("/api/public/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").exists())
                .andExpect(jsonPath("$.placementPercentage").exists())
                .andExpect(jsonPath("$.departmentStats").isArray());
    }
}
