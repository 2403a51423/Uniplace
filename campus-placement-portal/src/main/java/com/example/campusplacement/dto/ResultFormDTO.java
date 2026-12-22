package com.example.campusplacement.dto;

import com.example.campusplacement.entity.ResultStatus;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ResultFormDTO {

    @NotNull(message = "Application is required")
    private Long applicationId;

    @NotNull(message = "Result status is required")
    private ResultStatus resultStatus;

    private BigDecimal offeredPackage;
    private String offerLetterRef;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate joiningDate;

    private String remarks;

    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }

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
}
