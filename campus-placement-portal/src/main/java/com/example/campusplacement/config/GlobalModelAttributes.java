package com.example.campusplacement.config;

import com.example.campusplacement.entity.User;
import com.example.campusplacement.repository.UserRepository;
import com.example.campusplacement.service.NotificationService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Optional;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public GlobalModelAttributes(UserRepository userRepository, NotificationService notificationService) {
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @ModelAttribute("currentUser")
    public User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        Optional<User> user = userRepository.findByUsername(auth.getName());
        return user.orElse(null);
    }

    @ModelAttribute("userRole")
    public String userRole() {
        User u = currentUser();
        return u != null ? u.getRole().name() : null;
    }

    @ModelAttribute("dashboardUrl")
    public String dashboardUrl() {
        User u = currentUser();
        return u != null ? SecurityConfig.dashboardUrlForRole(u.getRole()) : "/login";
    }

    @ModelAttribute("unreadNotifications")
    public long unreadNotifications() {
        User u = currentUser();
        return u != null ? notificationService.countUnreadForUser(u) : 0L;
    }
}
