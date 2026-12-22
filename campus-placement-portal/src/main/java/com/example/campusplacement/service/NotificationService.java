package com.example.campusplacement.service;

import com.example.campusplacement.entity.*;
import com.example.campusplacement.repository.NotificationRepository;
import com.example.campusplacement.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Notification notifyUser(User user, String title, String message,
                                   NotificationType type, PlacementDrive drive) {
        Notification notification = new Notification(user, user.getRole().name(), title, message, type, drive);
        return notificationRepository.save(notification);
    }

    @Transactional
    public void notifyRole(Role role, String title, String message,
                           NotificationType type, PlacementDrive drive) {
        List<User> recipients = userRepository.findByRoleOrderByCreatedAtDesc(role);
        for (User recipient : recipients) {
            Notification n = new Notification(recipient, role.name(), title, message, type, drive);
            notificationRepository.save(n);
        }
    }

    @Transactional
    public void broadcast(String targetRole, String title, String message,
                          NotificationType type, PlacementDrive drive) {
        String normalized = (targetRole == null || targetRole.isBlank()) ? "ALL" : targetRole.toUpperCase();
        if ("ALL".equals(normalized)) {
            List<User> allUsers = userRepository.findAll();
            for (User u : allUsers) {
                notificationRepository.save(new Notification(u, "ALL", title, message, type, drive));
            }
        } else {
            try {
                Role role = Role.valueOf(normalized);
                notifyRole(role, title, message, type, drive);
            } catch (IllegalArgumentException ex) {
                notificationRepository.save(new Notification(null, normalized, title, message, type, drive));
            }
        }
    }

    public List<Notification> getNotificationsForUser(User user) {
        return notificationRepository.findForUser(user.getId(), user.getRole().name());
    }

    public long countUnreadForUser(User user) {
        return notificationRepository.countUnreadPersonal(user.getId());
    }

    @Transactional
    public void markAsRead(Long notificationId, User user) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            if (n.getUser() != null && n.getUser().getId().equals(user.getId())) {
                n.setRead(true);
                notificationRepository.save(n);
            }
        });
    }

    @Transactional
    public void markAllAsRead(User user) {
        List<Notification> list = notificationRepository.findForUser(user.getId(), user.getRole().name());
        for (Notification n : list) {
            if (n.getUser() != null && n.getUser().getId().equals(user.getId()) && !n.isRead()) {
                n.setRead(true);
                notificationRepository.save(n);
            }
        }
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }
}
