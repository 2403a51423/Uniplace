package com.example.campusplacement.dto;

import com.example.campusplacement.entity.NotificationType;
import jakarta.validation.constraints.NotBlank;

public class NotificationFormDTO {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Message is required")
    private String message;

    private String targetRole = "STUDENT";
    private NotificationType notificationType = NotificationType.ANNOUNCEMENT;
    private Long relatedDriveId;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public NotificationType getNotificationType() { return notificationType; }
    public void setNotificationType(NotificationType notificationType) { this.notificationType = notificationType; }

    public Long getRelatedDriveId() { return relatedDriveId; }
    public void setRelatedDriveId(Long relatedDriveId) { this.relatedDriveId = relatedDriveId; }
}
