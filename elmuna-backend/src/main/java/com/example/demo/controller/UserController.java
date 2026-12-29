package com.example.demo.controller;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.GuruRepository;
import com.example.demo.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final GuruRepository guruRepository;
    private final PasswordEncoder passwordEncoder;

    public record CreateUserRequest(
            @NotBlank @Size(max = 50) String username,
            @NotBlank @Size(min = 6) String password,
            @NotNull Role role,
            Long guruId,
            @Size(max = 20) String siswaNis
    ) {}

    public record UpdateStatusRequest(
            @NotNull Boolean isActive
    ) {}

    public record ResetPasswordRequest(
            @NotBlank @Size(min = 6) String passwordBaru
    ) {}

    public record UserResponse(
            Long id,
            String username,
            Role role,
            Long guruId,
            String siswaNis,
            Boolean isActive,
            LocalDateTime lastLogin,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    @GetMapping
    public List<UserResponse> getAll(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean active
    ) {
        List<User> list = (role != null)
                ? userRepository.findByRole(role)
                : userRepository.findAll();

        if (active != null) {
            list = list.stream()
                    .filter(u -> Boolean.TRUE.equals(u.getIsActive()) == active)
                    .toList();
        }

        return list.stream().map(this::toResponse).toList();
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateUserRequest request) {
        String username = request.username().trim();
        String siswaNis = (request.siswaNis() == null || request.siswaNis().trim().isEmpty())
                ? null
                : request.siswaNis().trim();
        Long guruId = request.guruId();

        if (userRepository.existsByUsername(username)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Username sudah digunakan"));
        }

        // Validasi kecocokan role dengan guruId / siswaNis
        if (request.role() == Role.ADMIN_TU) {
            if (guruId != null || siswaNis != null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Akun ADMIN_TU tidak boleh diisi guruId atau siswaNis"));
            }
        } else if (request.role() == Role.GURU) {
            if (guruId == null || siswaNis != null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Akun GURU wajib mengisi guruId dan mengosongkan siswaNis"));
            }
            if (!guruRepository.existsById(guruId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Data guru dengan ID tersebut tidak ditemukan"));
            }
            if (userRepository.existsByGuruId(guruId)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("message", "Guru ini sudah memiliki akun login"));
            }
        } else if (request.role() == Role.SISWA) {
            if (siswaNis == null || guruId != null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Akun SISWA wajib mengisi siswaNis dan mengosongkan guruId"));
            }
            if (userRepository.existsBySiswaNis(siswaNis)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("message", "Siswa dengan NIS tersebut sudah memiliki akun login"));
            }
        }

        User user = User.builder()
                .username(username)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(request.role())
                .guruId(guruId)
                .siswaNis(siswaNis)
                .isActive(true)
                .build();

        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            // Menangkap pelanggaran foreign key MySQL (mis. siswaNis tidak ada di tabel siswa)
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Relasi siswaNis tidak ditemukan di tabel siswa atau data bentrok"));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(user));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request,
            Authentication authentication
    ) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Akun tidak ditemukan"));
        }

        if (user.getUsername().equals(authentication.getName()) && !request.isActive()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Tidak dapat menonaktifkan akun yang sedang digunakan"));
        }

        user.setIsActive(request.isActive());
        user = userRepository.save(user);
        return ResponseEntity.ok(toResponse(user));
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<?> resetPassword(
            @PathVariable Long id,
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Akun tidak ditemukan"));
        }

        user.setPasswordHash(passwordEncoder.encode(request.passwordBaru()));
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "Password akun berhasil direset"));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(
                u.getId(),
                u.getUsername(),
                u.getRole(),
                u.getGuruId(),
                u.getSiswaNis(),
                u.getIsActive(),
                u.getLastLogin(),
                u.getCreatedAt(),
                u.getUpdatedAt()
        );
    }
}