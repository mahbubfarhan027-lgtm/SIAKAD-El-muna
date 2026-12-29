package com.example.demo.controller;

import com.example.demo.model.Guru;
import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.GuruRepository;
import com.example.demo.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/guru")
@RequiredArgsConstructor
public class GuruController {

    private final GuruRepository guruRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public record CreateGuruRequest(
            @Size(max = 30) String nip,
            @NotBlank @Size(max = 100) String namaLengkap,
            @Email @Size(max = 100) String email,
            @Size(max = 20) String noHp,
            @NotNull Guru.JenisKelamin jenisKelamin,
            @Size(max = 100) String bidangStudi,
            Boolean buatAkun,
            @Size(max = 50) String username,
            String passwordAwal
    ) {}

    public record UpdateGuruRequest(
            @Size(max = 30) String nip,
            @NotBlank @Size(max = 100) String namaLengkap,
            @Email @Size(max = 100) String email,
            @Size(max = 20) String noHp,
            @NotNull Guru.JenisKelamin jenisKelamin,
            @Size(max = 100) String bidangStudi,
            Boolean statusAktif
    ) {}

    public record GuruResponse(
            Long id,
            String nip,
            String namaLengkap,
            String email,
            String noHp,
            Guru.JenisKelamin jenisKelamin,
            String bidangStudi,
            Boolean statusAktif,
            Boolean punyaAkun,
            Long userId,
            String username,
            Boolean akunAktif,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    @GetMapping
    public List<GuruResponse> getAll(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean aktif
    ) {
        String keyword = normalizeBlank(q);
        List<Guru> list = (keyword != null)
                ? guruRepository.findByNamaLengkapContainingIgnoreCaseOrNipContainingIgnoreCase(keyword, keyword)
                : guruRepository.findAll();

        if (aktif != null) {
            list = list.stream()
                    .filter(g -> Boolean.TRUE.equals(g.getStatusAktif()) == aktif)
                    .toList();
        }

        // Ambil semua akun GURU sekali saja agar terhindar dari N+1 query
        Map<Long, User> userByGuruId = userRepository.findByRole(Role.GURU).stream()
                .filter(u -> u.getGuruId() != null)
                .collect(Collectors.toMap(User::getGuruId, u -> u, (a, b) -> a));

        return list.stream()
                .map(g -> toResponse(g, userByGuruId.get(g.getId())))
                .toList();
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        if (user.getGuruId() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Akun ini belum terhubung ke data guru"));
        }
        return guruRepository.findById(user.getGuruId())
                .<ResponseEntity<?>>map(guru -> ResponseEntity.ok(toResponse(guru, user)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Data guru tidak ditemukan")));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return guruRepository.findById(id)
                .<ResponseEntity<?>>map(guru -> {
                    User linkedUser = userRepository.findByGuruId(id).orElse(null);
                    return ResponseEntity.ok(toResponse(guru, linkedUser));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Data guru tidak ditemukan")));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> create(@Valid @RequestBody CreateGuruRequest request) {
        String nip = normalizeBlank(request.nip());
        String email = normalizeBlank(request.email());

        if (nip != null && guruRepository.existsByNip(nip)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "NIP sudah terdaftar"));
        }
        if (email != null && guruRepository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Email sudah terdaftar"));
        }

        boolean shouldCreateAccount = Boolean.TRUE.equals(request.buatAkun());
        String accountUsername = null;
        if (shouldCreateAccount) {
            accountUsername = normalizeBlank(request.username());
            if (accountUsername == null) {
                accountUsername = nip; // default username memakai NIP jika tidak diisi
            }
            if (accountUsername == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Username wajib diisi jika NIP kosong"));
            }
            if (userRepository.existsByUsername(accountUsername)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("message", "Username sudah digunakan"));
            }
            if (request.passwordAwal() == null || request.passwordAwal().trim().length() < 6) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "passwordAwal minimal 6 karakter"));
            }
        }

        Guru guru = Guru.builder()
                .nip(nip)
                .namaLengkap(request.namaLengkap().trim())
                .email(email)
                .noHp(normalizeBlank(request.noHp()))
                .jenisKelamin(request.jenisKelamin())
                .bidangStudi(normalizeBlank(request.bidangStudi()))
                .statusAktif(true)
                .build();
        guru = guruRepository.save(guru);

        User linkedUser = null;
        if (shouldCreateAccount) {
            linkedUser = User.builder()
                    .username(accountUsername)
                    .passwordHash(passwordEncoder.encode(request.passwordAwal()))
                    .role(Role.GURU)
                    .guruId(guru.getId())
                    .isActive(true)
                    .build();
            linkedUser = userRepository.save(linkedUser);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(guru, linkedUser));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateGuruRequest request
    ) {
        Guru guru = guruRepository.findById(id).orElse(null);
        if (guru == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Data guru tidak ditemukan"));
        }

        String nip = normalizeBlank(request.nip());
        String email = normalizeBlank(request.email());

        if (nip != null && !nip.equals(guru.getNip()) && guruRepository.existsByNip(nip)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "NIP sudah digunakan guru lain"));
        }
        if (email != null && !email.equals(guru.getEmail()) && guruRepository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Email sudah digunakan guru lain"));
        }

        guru.setNip(nip);
        guru.setNamaLengkap(request.namaLengkap().trim());
        guru.setEmail(email);
        guru.setNoHp(normalizeBlank(request.noHp()));
        guru.setJenisKelamin(request.jenisKelamin());
        guru.setBidangStudi(normalizeBlank(request.bidangStudi()));
        if (request.statusAktif() != null) {
            guru.setStatusAktif(request.statusAktif());
        }

        guru = guruRepository.save(guru);
        User linkedUser = userRepository.findByGuruId(id).orElse(null);
        return ResponseEntity.ok(toResponse(guru, linkedUser));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deactivate(@PathVariable Long id) {
        Guru guru = guruRepository.findById(id).orElse(null);
        if (guru == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Data guru tidak ditemukan"));
        }

        guru.setStatusAktif(false);
        guruRepository.save(guru);

        userRepository.findByGuruId(id).ifPresent(user -> {
            user.setIsActive(false);
            userRepository.save(user);
        });

        return ResponseEntity.ok(Map.of("message", "Guru dan akun login terkait berhasil dinonaktifkan"));
    }

    private GuruResponse toResponse(Guru g, User u) {
        return new GuruResponse(
                g.getId(),
                g.getNip(),
                g.getNamaLengkap(),
                g.getEmail(),
                g.getNoHp(),
                g.getJenisKelamin(),
                g.getBidangStudi(),
                g.getStatusAktif(),
                u != null,
                u != null ? u.getId() : null,
                u != null ? u.getUsername() : null,
                u != null ? u.getIsActive() : null,
                g.getCreatedAt(),
                g.getUpdatedAt()
        );
    }

    private String normalizeBlank(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}