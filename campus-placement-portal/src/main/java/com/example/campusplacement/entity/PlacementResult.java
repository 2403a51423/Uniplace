package com.example.campusplacement.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "placement_results")
public class PlacementResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private Application application;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "drive_id", nullable = false)
    private PlacementDrive drive;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(name = "result_status", nullable = false, length = 25)
    private ResultStatus resultStatus;

    @Column(name = "offered_package", precision = 10, scale = 2)
    private BigDecimal offeredPackage;

    @Column(name = "offer_letter_ref", length = 80)
    private String offerLetterRef;

    @Column(name = "joining_date")
    private LocalDate joiningDate;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "declared_at", nullable = false, updatable = false)
    private LocalDateTime declaredAt;

    @PrePersist
    protected void onCreate() {
        this.declaredAt = LocalDateTime.now();
    }

    public PlacementResult() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Application getApplication() { return application; }
    public void setApplication(Application application) { this.application = application; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public PlacementDrive getDrive() { return drive; }
    public void setDrive(PlacementDrive drive) { this.drive = drive; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    public ResultStatus getResultStatus() { return resultStatus; }
    public void setResultStatus(ResultStatus resultStatus) { this.resultStatus = resultStatus; }

    public BigDecimal getOfferedPackage() { return offeredPackage; }
    public void setOfferedPackage(BigDecimal offeredPackage) { this.offeredPackage = offeredPackage; }

    public String getOfferLetterRef() { return offerLetterRef; }
    public void setOfferLetterRef(String offerLetterRef) { this.offerLetterRef = offerLetterRef; }

    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getDeclaredAt() { return declaredAt; }
    public void setDeclaredAt(LocalDateTime declaredAt) { this.declaredAt = declaredAt; }
}
