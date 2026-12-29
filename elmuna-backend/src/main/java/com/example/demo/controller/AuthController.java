package com.example.demo.controller;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password
    ) {}

    public record ChangePasswordRequest(
            @NotBlank String passwordLama,
            @NotBlank @Size(min = 6) String passwordBaru
    ) {}

    public record UserSummary(
            Long id,
            String username,
            Role role,
            Long guruId,
            String siswaNis,
            Boolean isActive
    ) {}

    public record LoginResponse(
            String token,
            String tokenType,
            UserSummary user
    ) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
        } catch (DisabledException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Akun sedang dinonaktifkan"));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Username atau password salah"));
        }

        User user = userRepository.findByUsername(request.username()).orElseThrow();
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(new LoginResponse(token, "Bearer", toSummary(user)));
    }

    @GetMapping("/me")
    public ResponseEntity<UserSummary> me(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(toSummary(user));
    }

    @PutMapping("/password")
    public ResponseEntity<?> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        if (!passwordEncoder.matches(request.passwordLama(), user.getPasswordHash())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Password lama tidak sesuai"));
        }
        user.setPasswordHash(passwordEncoder.encode(request.passwordBaru()));
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "Password berhasil diperbarui"));
    }

    private UserSummary toSummary(User user) {
        return new UserSummary(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getGuruId(),
                user.getSiswaNis(),
                user.getIsActive()
        );
    }
}