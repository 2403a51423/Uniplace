package com.example.campusplacement.dto;

import com.example.campusplacement.entity.DriveStatus;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;

public class DriveFormDTO {

    private Long id;

    @NotNull(message = "Company is required")
    private Long companyId;

    private Long departmentId;

    @NotBlank(message = "Drive title is required")
    private String title;

    @NotBlank(message = "Job role is required")
    private String jobRole;

    @NotBlank(message = "Job description is required")
    private String jobDescription;

    @NotBlank(message = "Job type is required")
    private String jobType = "Full-Time";

    private String location;

    @NotNull(message = "Salary package (LPA) is required")
    @DecimalMin(value = "0.5", message = "Package must be at least 0.5 LPA")
    private BigDecimal salaryPackage;

    @NotBlank(message = "Academic year is required")
    private String academicYear = "2026-2027";

    @NotNull(message = "Drive date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate driveDate;

    @NotNull(message = "Application deadline is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate applicationDeadline;

    private Integer maxApplicants;

    private DriveStatus status = DriveStatus.OPEN;

    // Eligibility criteria fields
    @NotNull(message = "Minimum 10th % is required")
    @DecimalMin("0.0") @DecimalMax("100.0")
    private BigDecimal minTenthPercentage = BigDecimal.valueOf(60.0);

    @NotNull(message = "Minimum 12th % is required")
    @DecimalMin("0.0") @DecimalMax("100.0")
    private BigDecimal minTwelfthPercentage = BigDecimal.valueOf(60.0);

    @NotNull(message = "Minimum CGPA is required")
    @DecimalMin("0.0") @DecimalMax("10.0")
    private BigDecimal minCgpa = BigDecimal.valueOf(6.5);

    @NotNull(message = "Maximum backlogs is required")
    @Min(0)
    private Integer maxBacklogs = 0;

    private String allowedDepartments = "ALL";
    private String allowedYears = "ALL";
    private String additionalRequirements;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }

    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public BigDecimal getSalaryPackage() { return salaryPackage; }
    public void setSalaryPackage(BigDecimal salaryPackage) { this.salaryPackage = salaryPackage; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public LocalDate getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDate driveDate) { this.driveDate = driveDate; }

    public LocalDate getApplicationDeadline() { return applicationDeadline; }
    public void setApplicationDeadline(LocalDate applicationDeadline) { this.applicationDeadline = applicationDeadline; }

    public Integer getMaxApplicants() { return maxApplicants; }
    public void setMaxApplicants(Integer maxApplicants) { this.maxApplicants = maxApplicants; }

    public DriveStatus getStatus() { return status; }
    public void setStatus(DriveStatus status) { this.status = status; }

    public BigDecimal getMinTenthPercentage() { return minTenthPercentage; }
    public void setMinTenthPercentage(BigDecimal minTenthPercentage) { this.minTenthPercentage = minTenthPercentage; }

    public BigDecimal getMinTwelfthPercentage() { return minTwelfthPercentage; }
    public void setMinTwelfthPercentage(BigDecimal minTwelfthPercentage) { this.minTwelfthPercentage = minTwelfthPercentage; }

    public BigDecimal getMinCgpa() { return minCgpa; }
    public void setMinCgpa(BigDecimal minCgpa) { this.minCgpa = minCgpa; }

    public Integer getMaxBacklogs() { return maxBacklogs; }
    public void setMaxBacklogs(Integer maxBacklogs) { this.maxBacklogs = maxBacklogs; }

    public String getAllowedDepartments() { return allowedDepartments; }
    public void setAllowedDepartments(String allowedDepartments) { this.allowedDepartments = allowedDepartments; }

    public String getAllowedYears() { return allowedYears; }
    public void setAllowedYears(String allowedYears) { this.allowedYears = allowedYears; }

    public String getAdditionalRequirements() { return additionalRequirements; }
    public void setAdditionalRequirements(String additionalRequirements) { this.additionalRequirements = additionalRequirements; }
}
