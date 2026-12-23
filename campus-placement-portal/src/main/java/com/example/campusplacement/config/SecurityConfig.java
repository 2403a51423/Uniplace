package com.example.campusplacement.config;

import com.example.campusplacement.entity.Role;
import com.example.campusplacement.entity.User;
import com.example.campusplacement.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

import java.io.IOException;
import java.util.Optional;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;

    public SecurityConfig(UserDetailsService userDetailsService, UserRepository userRepository) {
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                // Static resources (including locally bundled offline vendor libs)
                .requestMatchers("/css/**", "/js/**", "/images/**", "/vendor/**", "/webjars/**", "/favicon.ico").permitAll()
                // Public pages
                .requestMatchers(
                    "/", "/about", "/contact", "/drives", "/drives/**",
                    "/companies/**", "/login", "/perform-login", "/access-denied",
                    "/student/login", "/student/register",
                    "/recruiter/login", "/recruiter/register",
                    "/officer/login", "/admin/login",
                    "/api/public/**"
                ).permitAll()
                // Role-protected dashboards & pages
                .requestMatchers("/student/**").hasRole("STUDENT")
                .requestMatchers("/recruiter/**").hasRole("RECRUITER")
                .requestMatchers("/officer/**").hasRole("OFFICER")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Shared authenticated endpoints
                .requestMatchers("/resumes/**", "/notifications/**", "/reports/**", "/api/**").authenticated()
                .anyRequest().authenticated()
            )
            .httpBasic(httpBasic -> httpBasic.disable())
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/perform-login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler(roleAwareSuccessHandler())
                .failureHandler(roleAwareFailureHandler())
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .sessionManagement(session -> session
                .sessionFixation().migrateSession()
                .maximumSessions(5)
                .expiredUrl("/login?expired=true")
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login"))
                .accessDeniedPage("/access-denied")
            );

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler roleAwareSuccessHandler() {
        return new AuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request,
                                                HttpServletResponse response,
                                                Authentication authentication) throws IOException, ServletException {
                String expectedRole = request.getParameter("expectedRole");
                String username = authentication.getName();
                Optional<User> userOpt = userRepository.findByUsername(username);

                if (userOpt.isEmpty()) {
                    response.sendRedirect("/login?error=true");
                    return;
                }

                User user = userOpt.get();
                Role actualRole = user.getRole();

                // Verify user logged in from the matching role portal when specified
                if (expectedRole != null && !expectedRole.isBlank()
                        && !expectedRole.equalsIgnoreCase(actualRole.name())) {
                    new SecurityContextLogoutHandler().logout(request, response, authentication);
                    SecurityContextHolder.clearContext();
                    response.sendRedirect(loginUrlForRole(expectedRole) + "?error=role_mismatch");
                    return;
                }

                response.sendRedirect(dashboardUrlForRole(actualRole));
            }
        };
    }

    @Bean
    public AuthenticationFailureHandler roleAwareFailureHandler() {
        return new AuthenticationFailureHandler() {
            @Override
            public void onAuthenticationFailure(HttpServletRequest request,
                                                HttpServletResponse response,
                                                AuthenticationException exception) throws IOException, ServletException {
                String expectedRole = request.getParameter("expectedRole");
                String target = loginUrlForRole(expectedRole);
                response.sendRedirect(target + "?error=invalid");
            }
        };
    }

    private String loginUrlForRole(String role) {
        if (role == null) return "/login";
        return switch (role.toUpperCase()) {
            case "STUDENT" -> "/student/login";
            case "RECRUITER" -> "/recruiter/login";
            case "OFFICER" -> "/officer/login";
            case "ADMIN" -> "/admin/login";
            default -> "/login";
        };
    }

    public static String dashboardUrlForRole(Role role) {
        return switch (role) {
            case STUDENT -> "/student/dashboard";
            case RECRUITER -> "/recruiter/dashboard";
            case OFFICER -> "/officer/dashboard";
            case ADMIN -> "/admin/dashboard";
        };
    }
}
