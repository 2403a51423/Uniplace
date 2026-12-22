package com.example.campusplacement.service;

import com.example.campusplacement.dto.AnalyticsSummaryDTO;
import com.example.campusplacement.dto.AnalyticsSummaryDTO.CompanyStat;
import com.example.campusplacement.dto.AnalyticsSummaryDTO.DepartmentStat;
import com.example.campusplacement.dto.AnalyticsSummaryDTO.LabelValue;
import com.example.campusplacement.entity.*;
import com.example.campusplacement.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final RecruiterRepository recruiterRepository;
    private final DepartmentRepository departmentRepository;
    private final PlacementResultRepository resultRepository;

    public AnalyticsService(StudentRepository studentRepository,
                            CompanyRepository companyRepository,
                            PlacementDriveRepository driveRepository,
                            ApplicationRepository applicationRepository,
                            InterviewRepository interviewRepository,
                            RecruiterRepository recruiterRepository,
                            DepartmentRepository departmentRepository,
                            PlacementResultRepository resultRepository) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.driveRepository = driveRepository;
        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
        this.recruiterRepository = recruiterRepository;
        this.departmentRepository = departmentRepository;
        this.resultRepository = resultRepository;
    }

    public AnalyticsSummaryDTO buildSummary() {
        AnalyticsSummaryDTO dto = new AnalyticsSummaryDTO();

        List<Student> allStudents = studentRepository.findAll();
        long totalStudents = allStudents.size();
        long verifiedStudents = allStudents.stream().filter(Student::isVerified).count();
        long eligibleStudents = allStudents.stream()
                .filter(s -> s.getCgpa() != null && s.getCgpa().compareTo(BigDecimal.valueOf(6.0)) >= 0
                        && (s.getActiveBacklogs() == null || s.getActiveBacklogs() <= 1))
                .count();
        long placedStudents = allStudents.stream()
                .filter(s -> s.getPlacementStatus() == PlacementStatus.PLACED)
                .count();

        dto.setTotalStudents(totalStudents);
        dto.setVerifiedStudents(verifiedStudents);
        dto.setEligibleStudents(eligibleStudents);
        dto.setPlacedStudents(placedStudents);
        dto.setTotalCompanies(companyRepository.count());
        dto.setOpenDrives(driveRepository.countByStatus(DriveStatus.OPEN));
        dto.setTotalDrives(driveRepository.count());
        dto.setTotalApplications(applicationRepository.count());
        dto.setShortlistedApplications(
                applicationRepository.countByStatus(ApplicationStatus.SHORTLISTED)
                        + applicationRepository.countByStatus(ApplicationStatus.INTERVIEW_SCHEDULED)
        );
        dto.setUpcomingInterviews(interviewRepository.countByScheduledAtAfter(LocalDateTime.now()));
        dto.setPendingRecruiters(recruiterRepository.countByApprovalStatus(ApprovalStatus.PENDING));

        double pct = totalStudents > 0 ? Math.round((placedStudents * 1000.0) / totalStudents) / 10.0 : 0.0;
        dto.setPlacementPercentage(pct);

        // Package statistics from selected results
        List<PlacementResult> selectedResults = resultRepository.findAll().stream()
                .filter(r -> (r.getResultStatus() == ResultStatus.SELECTED || r.getResultStatus() == ResultStatus.OFFER_ACCEPTED)
                        && r.getOfferedPackage() != null)
                .toList();

        if (!selectedResults.isEmpty()) {
            BigDecimal maxPkg = selectedResults.stream()
                    .map(PlacementResult::getOfferedPackage)
                    .max(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);
            BigDecimal sumPkg = selectedResults.stream()
                    .map(PlacementResult::getOfferedPackage)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal avgPkg = sumPkg.divide(BigDecimal.valueOf(selectedResults.size()), 2, RoundingMode.HALF_UP);
            dto.setHighestPackage(maxPkg);
            dto.setAveragePackage(avgPkg);
        }

        // Department-wise placement stats
        List<Department> departments = departmentRepository.findAll();
        List<DepartmentStat> deptStats = new ArrayList<>();
        for (Department d : departments) {
            long total = studentRepository.countByDepartmentId(d.getId());
            long placed = studentRepository.countByDepartmentIdAndPlacementStatus(d.getId(), PlacementStatus.PLACED);
            double rate = total > 0 ? Math.round((placed * 1000.0) / total) / 10.0 : 0.0;
            deptStats.add(new DepartmentStat(d.getCode(), d.getName(), total, placed, rate));
        }
        dto.setDepartmentStats(deptStats);

        // Application status breakdown
        List<LabelValue> statusBreakdown = new ArrayList<>();
        for (ApplicationStatus st : ApplicationStatus.values()) {
            statusBreakdown.add(new LabelValue(st.name().replace('_', ' '), applicationRepository.countByStatus(st)));
        }
        dto.setApplicationStatusBreakdown(statusBreakdown);

        // Top company selections
        Map<String, List<PlacementResult>> byCompany = selectedResults.stream()
                .collect(Collectors.groupingBy(r -> r.getCompany().getName()));

        List<CompanyStat> companyStats = byCompany.entrySet().stream()
                .map(entry -> {
                    List<PlacementResult> list = entry.getValue();
                    BigDecimal avg = list.stream()
                            .map(PlacementResult::getOfferedPackage)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(BigDecimal.valueOf(list.size()), 2, RoundingMode.HALF_UP);
                    return new CompanyStat(entry.getKey(), list.size(), avg);
                })
                .sorted(Comparator.comparingLong(CompanyStat::selectedCount).reversed())
                .limit(6)
                .toList();
        dto.setTopCompanyPlacements(companyStats);

        return dto;
    }
}
