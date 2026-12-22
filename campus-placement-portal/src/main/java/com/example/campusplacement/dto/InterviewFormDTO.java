package com.example.campusplacement.dto;

import com.example.campusplacement.entity.InterviewMode;
import com.example.campusplacement.entity.InterviewRoundType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

public class InterviewFormDTO {

    @NotNull(message = "Application is required")
    private Long applicationId;

    @NotBlank(message = "Round name is required")
    private String roundName;

    @NotNull(message = "Round type is required")
    private InterviewRoundType roundType = InterviewRoundType.TECHNICAL;

    @NotNull(message = "Schedule date and time is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime scheduledAt;

    @NotNull(message = "Interview mode is required")
    private InterviewMode mode = InterviewMode.ONLINE;

    @NotBlank(message = "Venue or meeting link is required")
    private String venueOrLink;

    private String interviewerName;

    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }

    public String getRoundName() { return roundName; }
    public void setRoundName(String roundName) { this.roundName = roundName; }

    public InterviewRoundType getRoundType() { return roundType; }
    public void setRoundType(InterviewRoundType roundType) { this.roundType = roundType; }

    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }

    public InterviewMode getMode() { return mode; }
    public void setMode(InterviewMode mode) { this.mode = mode; }

    public String getVenueOrLink() { return venueOrLink; }
    public void setVenueOrLink(String venueOrLink) { this.venueOrLink = venueOrLink; }

    public String getInterviewerName() { return interviewerName; }
    public void setInterviewerName(String interviewerName) { this.interviewerName = interviewerName; }
}
