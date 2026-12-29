package com.example.demo.controller;

import com.example.demo.model.Siswa;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.SiswaService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/siswa")
public class SiswaController {

    private final SiswaService siswaService;
    private final UserRepository userRepository;

    public SiswaController(SiswaService siswaService, UserRepository userRepository) {
        this.siswaService = siswaService;
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        if (user.getSiswaNis() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Akun ini belum terhubung ke data siswa."));
        }
      try {Siswa siswa = siswaService.getSiswaByNis(user.getSiswaNis());
        if (siswa == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Data siswa tidak ditemukan."));
        }
        return ResponseEntity.ok(siswa);
    } catch (IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", e.getMessage()));
    }
    }
        

    @GetMapping
    public List<Siswa> getSiswa(
            @RequestParam(required = false) String jenjang,
            @RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return siswaService.cariSiswa(keyword);
        }
        if (jenjang != null && !jenjang.isBlank() && !"SEMUA".equalsIgnoreCase(jenjang)) {
            return siswaService.getSiswaByJenjang(jenjang);
        }
        return siswaService.getAllSiswaAktif();
    }

    @GetMapping("/{nis}")
    public Siswa getSiswaByNis(@PathVariable String nis) {
        return siswaService.getSiswaByNis(nis);
    }

    @PostMapping
    public Siswa tambahSiswa(@RequestBody Siswa siswa) {
        return siswaService.tambahSiswa(siswa);
    }

    @PutMapping("/{nis}")
    public Siswa updateSiswa(@PathVariable String nis, @RequestBody Siswa siswa) {
        return siswaService.updateSiswa(nis, siswa);
    }

    @DeleteMapping("/{nis}")
    public ResponseEntity<?> nonaktifkanSiswa(@PathVariable String nis) {
        siswaService.nonaktifkanSiswa(nis);
        return ResponseEntity.ok(Map.of("pesan", "Siswa NIS " + nis + " berhasil dinonaktifkan."));
        
    }
}