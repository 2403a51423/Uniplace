package com.example.campusplacement.dto;

import java.util.ArrayList;
import java.util.List;

public class EligibilityCheckResultDTO {

    public record CriterionCheck(String name, String required, String actual, boolean passed) {}

    private boolean eligible;
    private String summary;
    private List<CriterionCheck> checks = new ArrayList<>();

    public EligibilityCheckResultDTO() {}

    public EligibilityCheckResultDTO(boolean eligible, String summary, List<CriterionCheck> checks) {
        this.eligible = eligible;
        this.summary = summary;
        this.checks = checks;
    }

    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public List<CriterionCheck> getChecks() { return checks; }
    public void setChecks(List<CriterionCheck> checks) { this.checks = checks; }
}
