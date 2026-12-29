package com.example.demo.config;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin.tu")) {
            User admin = User.builder()
                    .username("admin.tu")
                    .passwordHash(passwordEncoder.encode("admin123")) // ganti segera lewat /api/auth/password
                    .role(Role.ADMIN_TU)
                    .isActive(true)
                    .build();
            userRepository.save(admin);
        }
    }
}