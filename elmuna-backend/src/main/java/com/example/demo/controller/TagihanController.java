package com.example.demo.controller;

import com.example.demo.model.JenisTagihan;
import com.example.demo.model.TagihanSiswa;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.TagihanService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class TagihanController {

    private final TagihanService tagihanService;
    private final UserRepository userRepository;

    public TagihanController(TagihanService tagihanService, UserRepository userRepository) {
        this.tagihanService = tagihanService;
        this.userRepository = userRepository;
    }

    @GetMapping("/tagihan/me")
    public ResponseEntity<?> getMyTagihan(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        if (user.getSiswaNis() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Akun ini belum terhubung ke data siswa."));
        }
        List<TagihanSiswa> list = tagihanService.getTagihanByNis(user.getSiswaNis());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/tarif")
    public List<JenisTagihan> getAllTarif() {
        return tagihanService.getAllJenisTagihan();
    }

    @PostMapping("/tarif")
    public JenisTagihan tambahTarif(@RequestBody JenisTagihan jenisTagihan) {
        return tagihanService.tambahJenisTagihan(jenisTagihan);
    }

    @GetMapping("/tagihan/siswa/{nis}")
    public List<TagihanSiswa> getSemuaTagihanSiswa(@PathVariable String nis) {
        return tagihanService.getTagihanByNis(nis);
    }

    @GetMapping("/tagihan/siswa/{nis}/belum-lunas")
    public List<TagihanSiswa> getTagihanBelumLunas(@PathVariable String nis) {
        return tagihanService.getTagihanBelumLunasByNis(nis);
    }

    @PostMapping("/tagihan/generate/{jenisTagihanId}")
    public ResponseEntity<?> generateTagihanMassal(@PathVariable Long jenisTagihanId) {
        int jumlahTerbit = tagihanService.generateTagihanMassal(jenisTagihanId);
        return ResponseEntity.ok(Map.of(
                "jumlahTerbit", jumlahTerbit,
                "pesan", "Berhasil menerbitkan tagihan untuk " + jumlahTerbit + " siswa."
        ));
    }
}