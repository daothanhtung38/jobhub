package com.jubhub.config;

import com.jubhub.model.enums.RoleType;
import com.jubhub.security.CustomUserDetails;
import com.jubhub.security.CustomUserDetailsService;
import com.jubhub.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/**",
                                "/api/v1/auth/**",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/api/skills/search"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/jobs", "/api/jobs/*", "/api/companies/*",
                                "/api/companies/*/page").permitAll()
                        .requestMatchers("/api/admin/companies/*/recruiters/*",
                                "/api/admin/company-requests", "/api/admin/company-requests/**",
                                "/api/admin/jobs", "/api/admin/jobs/**")
                        .access(activeRole(RoleType.ROLE_ADMIN))
                        // 2. CHỈ TÀI KHOẢN ADMIN MỚI ĐƯỢC VÀO TẤT CẢ CÁC API /api/admin/**
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/candidates/cvs", "/api/candidates/cvs/**").hasRole("CANDIDATE")
                        .requestMatchers("/api/candidates/me/completion", "/api/candidates/me/preview").hasRole("CANDIDATE")
                        .requestMatchers("/api/candidates/saved-jobs", "/api/candidates/saved-jobs/**",
                                "/api/candidates/job-applications", "/api/candidates/job-applications/**",
                                "/api/candidates/application-notifications", "/api/candidates/application-notifications/**")
                        .access(activeRole(RoleType.ROLE_CANDIDATE))
                        .requestMatchers("/api/recruiters/**")
                        .access(activeRole(RoleType.ROLE_RECRUITER))

                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private AuthorizationManager<RequestAuthorizationContext> activeRole(RoleType role) {
        return (authentication, context) -> {
            var account = authentication.get();
            boolean authorized = account.getPrincipal() instanceof CustomUserDetails details
                    && details.isEnabled()
                    && account.getAuthorities().stream().anyMatch(
                            authority -> role.name().equals(authority.getAuthority()));
            return new AuthorizationDecision(authorized);
        };
    }
}
