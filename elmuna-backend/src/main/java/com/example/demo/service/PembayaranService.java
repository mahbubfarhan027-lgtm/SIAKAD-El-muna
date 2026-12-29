package com.example.demo.service;

import com.example.demo.model.TagihanSiswa;
import com.example.demo.model.TransaksiPembayaran;
import com.example.demo.repository.SiswaRepository;
import com.example.demo.repository.TagihanSiswaRepository;
import com.example.demo.repository.TransaksiPembayaranRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PembayaranService {

    private final TransaksiPembayaranRepository transaksiRepository;
    private final TagihanSiswaRepository tagihanRepository;
    private final SiswaRepository siswaRepository;

    public PembayaranService(TransaksiPembayaranRepository transaksiRepository,
                             TagihanSiswaRepository tagihanRepository,
                             SiswaRepository siswaRepository) {
        this.transaksiRepository = transaksiRepository;
        this.tagihanRepository = tagihanRepository;
        this.siswaRepository = siswaRepository;
    }

    @Transactional
    public TransaksiPembayaran prosesPembayaran(Long tagihanId, Long nominalBayar, String metodeBayar, String namaKasir) {
        if (nominalBayar == null || nominalBayar <= 0) {
            throw new IllegalArgumentException("Nominal pembayaran harus lebih dari Rp 0.");
        }

        TagihanSiswa tagihan = tagihanRepository.findById(tagihanId)
                .orElseThrow(() -> new IllegalArgumentException("Data tagihan tidak ditemukan."));

        if ("LUNAS".equalsIgnoreCase(tagihan.getStatusBayar())) {
            throw new IllegalArgumentException("Tagihan ini sudah berstatus LUNAS.");
        }

        if (nominalBayar > tagihan.getSisaTagihan()) {
            throw new IllegalArgumentException("Nominal bayar (Rp " + nominalBayar +
                    ") melebihi sisa tagihan (Rp " + tagihan.getSisaTagihan() + ").");
        }

        // 1. Potong sisa tagihan dan perbarui status (LUNAS atau CICIL)
        long sisaBaru = tagihan.getSisaTagihan() - nominalBayar;
        tagihan.setSisaTagihan(sisaBaru);
        tagihan.setStatusBayar(sisaBaru == 0 ? "LUNAS" : "CICIL");
        tagihanRepository.save(tagihan);

        // 2. Buat nomor kuitansi otomatis harian: KWT-YYYYMMDD-001
        String tanggalStr = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String prefix = "KWT-" + tanggalStr + "-";
        long urutan = transaksiRepository.countByNoKwitansiStartingWith(prefix) + 1;
        String noKwitansi = prefix + String.format("%03d", urutan);

        // 3. Simpan riwayat transaksi pembayaran
        TransaksiPembayaran trx = new TransaksiPembayaran();
        trx.setNoKwitansi(noKwitansi);
        trx.setTagihanSiswa(tagihan);
        trx.setNominalBayar(nominalBayar);
        trx.setTanggalBayar(LocalDateTime.now());
        trx.setMetodeBayar(metodeBayar != null && !metodeBayar.isBlank() ? metodeBayar : "TUNAI");
        trx.setNamaKasir(namaKasir != null && !namaKasir.isBlank() ? namaKasir : "Admin TU");

        return transaksiRepository.save(trx);
    }

    public List<TransaksiPembayaran> getTransaksiTerbaru() {
        return transaksiRepository.findTop10ByOrderByTanggalBayarDesc();
    }

    public List<TransaksiPembayaran> getTransaksiHariIni() {
        LocalDate today = LocalDate.now();
        return transaksiRepository.findByTanggalBayarBetweenOrderByTanggalBayarDesc(
                today.atStartOfDay(), today.atTime(LocalTime.MAX));
    }

    public Map<String, Object> getRingkasanDashboard() {
        LocalDate today = LocalDate.now();
        LocalDateTime awalHari = today.atStartOfDay();
        LocalDateTime akhirHari = today.atTime(LocalTime.MAX);
        LocalDateTime awalBulan = today.withDayOfMonth(1).atStartOfDay();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalSiswaAktif", siswaRepository.countByStatusAktifTrue());
        stats.put("pemasukanHariIni", transaksiRepository.sumPemasukanBetween(awalHari, akhirHari));
        stats.put("pemasukanBulanIni", transaksiRepository.sumPemasukanBetween(awalBulan, akhirHari));
        stats.put("totalTunggakan", tagihanRepository.sumTotalTunggakan());
        return stats;
    }
}