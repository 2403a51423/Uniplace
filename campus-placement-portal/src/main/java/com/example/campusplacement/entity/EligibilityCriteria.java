package com.example.campusplacement.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "eligibility_criteria")
public class EligibilityCriteria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drive_id", nullable = false, unique = true)
    private PlacementDrive drive;

    @Column(name = "min_tenth_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal minTenthPercentage = BigDecimal.valueOf(60.00);

    @Column(name = "min_twelfth_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal minTwelfthPercentage = BigDecimal.valueOf(60.00);

    @Column(name = "min_cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal minCgpa = BigDecimal.valueOf(6.00);

    @Column(name = "max_backlogs", nullable = false)
    private Integer maxBacklogs = 0;

    @Column(name = "allowed_departments", length = 500)
    private String allowedDepartments = "ALL";

    @Column(name = "allowed_years", length = 200)
    private String allowedYears = "ALL";

    @Column(name = "additional_requirements", columnDefinition = "TEXT")
    private String additionalRequirements;

    public EligibilityCriteria() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PlacementDrive getDrive() { return drive; }
    public void setDrive(PlacementDrive drive) { this.drive = drive; }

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
