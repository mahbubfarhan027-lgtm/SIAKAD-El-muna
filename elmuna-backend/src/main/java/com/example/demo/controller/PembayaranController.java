package com.example.demo.controller;

import com.example.demo.model.TransaksiPembayaran;
import com.example.demo.model.User;
import com.example.demo.repository.TransaksiPembayaranRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.PembayaranService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/pembayaran")
public class PembayaranController {

    private final PembayaranService pembayaranService;
    private final UserRepository userRepository;
    private final TransaksiPembayaranRepository transaksiPembayaranRepository;

    public PembayaranController(
            PembayaranService pembayaranService,
            UserRepository userRepository,
            TransaksiPembayaranRepository transaksiPembayaranRepository) {
        this.pembayaranService = pembayaranService;
        this.userRepository = userRepository;
        this.transaksiPembayaranRepository = transaksiPembayaranRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyPembayaran(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        if (user.getSiswaNis() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Akun ini belum terhubung ke data siswa."));
        }
        List<TransaksiPembayaran> list =
                transaksiPembayaranRepository.findByTagihanSiswa_Siswa_NisOrderByTanggalBayarDesc(
                        user.getSiswaNis()
                );
        return ResponseEntity.ok(list);
    }

    @PostMapping
    public TransaksiPembayaran bayarTagihan(@RequestBody BayarRequest request) {
        return pembayaranService.prosesPembayaran(
                request.getTagihanId(),
                request.getNominalBayar(),
                request.getMetodeBayar(),
                request.getNamaKasir()
        );
    }

    @GetMapping("/terbaru")
    public List<TransaksiPembayaran> getTransaksiTerbaru() {
        return pembayaranService.getTransaksiTerbaru();
    }

    @GetMapping("/hari-ini")
    public List<TransaksiPembayaran> getTransaksiHariIni() {
        return pembayaranService.getTransaksiHariIni();
    }

    @GetMapping("/dashboard")
    public Map<String, Object> getRingkasanDashboard() {
        return pembayaranService.getRingkasanDashboard();
    }

    public static class BayarRequest {
        private Long tagihanId;
        private Long nominalBayar;
        private String metodeBayar;
        private String namaKasir;

        public Long getTagihanId() { return tagihanId; }
        public void setTagihanId(Long tagihanId) { this.tagihanId = tagihanId; }
        public Long getNominalBayar() { return nominalBayar; }
        public void setNominalBayar(Long nominalBayar) { this.nominalBayar = nominalBayar; }
        public String getMetodeBayar() { return metodeBayar; }
        public void setMetodeBayar(String metodeBayar) { this.metodeBayar = metodeBayar; }
        public String getNamaKasir() { return namaKasir; }
        public void setNamaKasir(String namaKasir) { this.namaKasir = namaKasir; }
    }
}