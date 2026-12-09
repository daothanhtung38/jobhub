package com.jubhub.config;

import com.jubhub.model.entity.Language;
import com.jubhub.model.entity.Role;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.RoleType;
import com.jubhub.model.enums.UserStatus;
import com.jubhub.respository.LanguageRepository;
import com.jubhub.respository.RoleRepository;
import com.jubhub.respository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final LanguageRepository languageRepository;
    private final PasswordEncoder passwordEncoder;
    @Override
    public void run(String... args) {
        initRoles();
        initDefaultAdmin();
        initDefaultLanguages();
    }

    private void initRoles() {
        for (RoleType roleType : RoleType.values()) {
            if (!roleRepository.existsByName(roleType)) {
                String description = switch (roleType) {
                    case ROLE_CANDIDATE -> "Vai trò ứng viên tìm việc";
                    case ROLE_RECRUITER -> "Vai trò nhà tuyển dụng";
                    case ROLE_ADMIN -> "Vai trò quản trị viên hệ thống";
                };

                Role role = Role.builder()
                        .name(roleType)
                        .description(description)
                        .isSystem(true)
                        .build();

                roleRepository.save(role);
                log.info("Khởi tạo vai trò hệ thống: {}", roleType);
            }
        }
    }

    private void initDefaultAdmin() {
        String adminEmail = "admin@jobhub.com";
        if (!userRepository.existsByEmail(adminEmail)) {
            Role adminRole = roleRepository.findByName(RoleType.ROLE_ADMIN)
                    .orElseThrow(() -> new IllegalStateException("Chưa tìm thấy role ROLE_ADMIN"));

            User admin = User.builder()
                    .email(adminEmail)
                    .passwordHash(passwordEncoder.encode("Admin@123456"))
                    .fullName("System Administrator")
                    .status(UserStatus.ACTIVE)
                    .emailVerified(true)
                    .roles(new HashSet<>(Collections.singletonList(adminRole)))
                    .build();

            userRepository.save(admin);
            log.info(">>> Đã khởi tạo tài khoản Admin mặc định: email='{}', password='{}'", adminEmail, "Admin@123456");
        }
    }

    private void initDefaultLanguages() {
        Map<String, String> defaultLanguages = Map.of(
                "en", "Tiếng Anh",
                "ja", "Tiếng Nhật",
                "ko", "Tiếng Hàn",
                "zh", "Tiếng Trung",
                "fr", "Tiếng Pháp",
                "de", "Tiếng Đức"
        );

        defaultLanguages.forEach((code, name) -> {
            if (!languageRepository.existsByCodeIgnoreCase(code)) {
                languageRepository.save(Language.builder()
                        .code(code)
                        .name(name)
                        .build());
                log.info("Khởi tạo danh mục ngoại ngữ: {} ({})", name, code);
            }
        });
    }
}

