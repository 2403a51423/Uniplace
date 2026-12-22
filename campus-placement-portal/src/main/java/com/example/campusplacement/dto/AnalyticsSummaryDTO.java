package com.example.campusplacement.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AnalyticsSummaryDTO {

    public record LabelValue(String label, long value) {}
    public record DepartmentStat(String code, String name, long total, long placed, double rate) {}
    public record CompanyStat(String companyName, long selectedCount, BigDecimal avgPackage) {}

    private long totalStudents;
    private long verifiedStudents;
    private long eligibleStudents;
    private long placedStudents;
    private long totalCompanies;
    private long openDrives;
    private long totalDrives;
    private long totalApplications;
    private long shortlistedApplications;
    private long upcomingInterviews;
    private long pendingRecruiters;
    private double placementPercentage;
    private BigDecimal highestPackage = BigDecimal.ZERO;
    private BigDecimal averagePackage = BigDecimal.ZERO;

    private List<DepartmentStat> departmentStats = new ArrayList<>();
    private List<LabelValue> applicationStatusBreakdown = new ArrayList<>();
    private List<CompanyStat> topCompanyPlacements = new ArrayList<>();

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getVerifiedStudents() { return verifiedStudents; }
    public void setVerifiedStudents(long verifiedStudents) { this.verifiedStudents = verifiedStudents; }

    public long getEligibleStudents() { return eligibleStudents; }
    public void setEligibleStudents(long eligibleStudents) { this.eligibleStudents = eligibleStudents; }

    public long getPlacedStudents() { return placedStudents; }
    public void setPlacedStudents(long placedStudents) { this.placedStudents = placedStudents; }

    public long getTotalCompanies() { return totalCompanies; }
    public void setTotalCompanies(long totalCompanies) { this.totalCompanies = totalCompanies; }

    public long getOpenDrives() { return openDrives; }
    public void setOpenDrives(long openDrives) { this.openDrives = openDrives; }

    public long getTotalDrives() { return totalDrives; }
    public void setTotalDrives(long totalDrives) { this.totalDrives = totalDrives; }

    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }

    public long getShortlistedApplications() { return shortlistedApplications; }
    public void setShortlistedApplications(long shortlistedApplications) { this.shortlistedApplications = shortlistedApplications; }

    public long getUpcomingInterviews() { return upcomingInterviews; }
    public void setUpcomingInterviews(long upcomingInterviews) { this.upcomingInterviews = upcomingInterviews; }

    public long getPendingRecruiters() { return pendingRecruiters; }
    public void setPendingRecruiters(long pendingRecruiters) { this.pendingRecruiters = pendingRecruiters; }

    public double getPlacementPercentage() { return placementPercentage; }
    public void setPlacementPercentage(double placementPercentage) { this.placementPercentage = placementPercentage; }

    public BigDecimal getHighestPackage() { return highestPackage; }
    public void setHighestPackage(BigDecimal highestPackage) { this.highestPackage = highestPackage; }

    public BigDecimal getAveragePackage() { return averagePackage; }
    public void setAveragePackage(BigDecimal averagePackage) { this.averagePackage = averagePackage; }

    public List<DepartmentStat> getDepartmentStats() { return departmentStats; }
    public void setDepartmentStats(List<DepartmentStat> departmentStats) { this.departmentStats = departmentStats; }

    public List<LabelValue> getApplicationStatusBreakdown() { return applicationStatusBreakdown; }
    public void setApplicationStatusBreakdown(List<LabelValue> applicationStatusBreakdown) { this.applicationStatusBreakdown = applicationStatusBreakdown; }

    public List<CompanyStat> getTopCompanyPlacements() { return topCompanyPlacements; }
    public void setTopCompanyPlacements(List<CompanyStat> topCompanyPlacements) { this.topCompanyPlacements = topCompanyPlacements; }
}
