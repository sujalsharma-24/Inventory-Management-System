package com.ims.config;

import com.ims.enums.Role;
import com.ims.model.User;
import com.ims.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Data initializer that creates default admin user on application startup.
 * Runs automatically after the Spring application context is initialized.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create default admin user if no users exist
        if (userRepository.count() == 0) {
            User admin = User.builder()
                    .username("admin")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .email("admin@ims.com")
                    .role(Role.ADMIN)
                    .isActive(true)
                    .build();

            userRepository.save(admin);
            log.info("Default admin user created: username=admin, password=admin123");

            User manager = User.builder()
                    .username("manager")
                    .passwordHash(passwordEncoder.encode("manager123"))
                    .email("manager@ims.com")
                    .role(Role.MANAGER)
                    .isActive(true)
                    .build();
            userRepository.save(manager);
            log.info("Default manager user created: username=manager, password=manager123");

            User staff = User.builder()
                    .username("staff")
                    .passwordHash(passwordEncoder.encode("staff123"))
                    .email("staff@ims.com")
                    .role(Role.STAFF)
                    .isActive(true)
                    .build();
            userRepository.save(staff);
            log.info("Default staff user created: username=staff, password=staff123");
        }
    }
}
