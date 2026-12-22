package com.example.campusplacement.service;

import com.example.campusplacement.dto.EligibilityCheckResultDTO;
import com.example.campusplacement.dto.EligibilityCheckResultDTO.CriterionCheck;
import com.example.campusplacement.entity.EligibilityCriteria;
import com.example.campusplacement.entity.PlacementDrive;
import com.example.campusplacement.entity.Student;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EligibilityService {

    /**
     * Evaluates a student's academic profile against a placement drive's eligibility criteria.
     * Returns a structured breakdown with pass/fail status for each individual criterion.
     */
    public EligibilityCheckResultDTO checkEligibility(Student student, PlacementDrive drive) {
        List<CriterionCheck> checks = new ArrayList<>();
        EligibilityCriteria criteria = drive.getEligibilityCriteria();

        if (criteria == null) {
            return new EligibilityCheckResultDTO(true, "No specific eligibility restrictions set for this drive.", checks);
        }

        // 1. 10th percentage check
        BigDecimal studentTenth = student.getTenthPercentage();
        boolean tenthOk = studentTenth != null && studentTenth.compareTo(criteria.getMinTenthPercentage()) >= 0;
        checks.add(new CriterionCheck(
                "10th Percentage",
                ">= " + criteria.getMinTenthPercentage() + "%",
                studentTenth != null ? studentTenth + "%" : "Not provided",
                tenthOk
        ));

        // 2. 12th percentage check
        BigDecimal studentTwelfth = student.getTwelfthPercentage();
        boolean twelfthOk = studentTwelfth != null && studentTwelfth.compareTo(criteria.getMinTwelfthPercentage()) >= 0;
        checks.add(new CriterionCheck(
                "12th Percentage",
                ">= " + criteria.getMinTwelfthPercentage() + "%",
                studentTwelfth != null ? studentTwelfth + "%" : "Not provided",
                twelfthOk
        ));

        // 3. CGPA check
        BigDecimal studentCgpa = student.getCgpa();
        boolean cgpaOk = studentCgpa != null && studentCgpa.compareTo(criteria.getMinCgpa()) >= 0;
        checks.add(new CriterionCheck(
                "Minimum CGPA",
                ">= " + criteria.getMinCgpa(),
                studentCgpa != null ? studentCgpa.toPlainString() : "Not provided",
                cgpaOk
        ));

        // 4. Active backlogs check
        int studentBacklogs = student.getActiveBacklogs() != null ? student.getActiveBacklogs() : 0;
        boolean backlogsOk = studentBacklogs <= criteria.getMaxBacklogs();
        checks.add(new CriterionCheck(
                "Active Backlogs",
                "<= " + criteria.getMaxBacklogs(),
                String.valueOf(studentBacklogs),
                backlogsOk
        ));

        // 5. Department check
        String allowedDepts = criteria.getAllowedDepartments();
        String studentDeptCode = student.getDepartment() != null ? student.getDepartment().getCode() : "";
        boolean deptOk = isAllowedValue(allowedDepts, studentDeptCode);
        checks.add(new CriterionCheck(
                "Department",
                (allowedDepts == null || allowedDepts.isBlank() || allowedDepts.equalsIgnoreCase("ALL")) ? "All Departments" : allowedDepts,
                studentDeptCode.isBlank() ? "Not set" : studentDeptCode,
                deptOk
        ));

        // 6. Academic Year check
        String allowedYears = criteria.getAllowedYears();
        String studentYear = student.getAcademicYear() != null ? student.getAcademicYear() : "";
        boolean yearOk = isAllowedValue(allowedYears, studentYear);
        checks.add(new CriterionCheck(
                "Academic Year",
                (allowedYears == null || allowedYears.isBlank() || allowedYears.equalsIgnoreCase("ALL")) ? "All Years" : allowedYears,
                studentYear.isBlank() ? "Not set" : studentYear,
                yearOk
        ));

        List<String> failedReasons = checks.stream()
                .filter(c -> !c.passed())
                .map(c -> c.name() + " (required " + c.required() + ", yours " + c.actual() + ")")
                .collect(Collectors.toList());

        boolean eligible = failedReasons.isEmpty();
        String summary = eligible
                ? "You meet all eligibility criteria for this placement drive."
                : "Not eligible: " + String.join("; ", failedReasons);

        return new EligibilityCheckResultDTO(eligible, summary, checks);
    }

    private boolean isAllowedValue(String allowedList, String actualValue) {
        if (allowedList == null || allowedList.isBlank() || allowedList.trim().equalsIgnoreCase("ALL")) {
            return true;
        }
        if (actualValue == null || actualValue.isBlank()) {
            return false;
        }
        return Arrays.stream(allowedList.split(","))
                .map(String::trim)
                .anyMatch(item -> item.equalsIgnoreCase(actualValue.trim()) || item.equalsIgnoreCase("ALL"));
    }
}
