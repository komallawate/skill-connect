package com.skillconnect.config;

import com.skillconnect.entity.User;
import com.skillconnect.enums.Role;
import com.skillconnect.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Slf4j
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Create default admin user if not exists
            if (!userRepository.existsByEmail("admin@skillconnect.in")) {
                User admin = User.builder()
                        .name("Admin")
                        .email("admin@skillconnect.in")
                        .password(passwordEncoder.encode("admin123"))
                        .phone("9999999999")
                        .city("Mumbai")
                        .state("Maharashtra")
                        .role(Role.ADMIN)
                        .build();
                userRepository.save(admin);
                log.info("✅ Default admin created: admin@skillconnect.in / admin123");
            }
            log.info("🚀 SkillConnect API started successfully!");
            log.info("📄 Swagger UI: http://localhost:8080/swagger-ui.html");
            log.info("🗄️  H2 Console: http://localhost:8080/h2-console");
        };
    }
}
