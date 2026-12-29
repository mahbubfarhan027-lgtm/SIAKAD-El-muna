package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/akademik")
@RequiredArgsConstructor
public class AkademikController {

    private static final BigDecimal BOBOT_TUGAS = new BigDecimal("0.30");
    private static final BigDecimal BOBOT_UTS = new BigDecimal("0.30");
    private static final BigDecimal BOBOT_UAS = new BigDecimal("0.40");

    private final UserRepository userRepository;
    private final GuruRepository guruRepository;
    private final SiswaRepository siswaRepository;
    private final MataPelajaranRepository mapelRepository;
    private final WaliKelasRepository waliKelasRepository;
    private final JadwalPelajaranRepository jadwalRepository;
    private final PresensiRepository presensiRepository;
    private final NilaiRepository nilaiRepository;
    private final SuratPeringatanSkRepository skRepository;

    // ===== DTO =====
    public record JadwalView(
            Long id, Long mapelId, String kodeMapel, String namaMapel,
            Long guruId, String namaGuru, String jenjang, String kelas,
            String hari, String jamMulai, String jamSelesai, String ruangan, String semester
    ) {}

    public record SiswaRingkas(String nis, String nama, String jenisKelamin, String jenjang, String kelas) {}

    public record PresensiEntry(
            String siswaNis, String namaSiswa, String jenisKelamin,
            String status, String keterangan
    ) {}

    public record PresensiItemRequest(
            @NotBlank String siswaNis,
            @NotNull Presensi.StatusPresensi status,
            @Size(max = 150) String keterangan
    ) {}

    public record SavePresensiRequest(
            @NotNull Long jadwalId,
            @NotNull LocalDate tanggal,
            @NotEmpty List<@Valid PresensiItemRequest> items
    ) {}

    public record NilaiView(
            String siswaNis, String namaSiswa, Long mapelId, String kodeMapel, String namaMapel,
            Integer kkm, String semester, BigDecimal tugas, BigDecimal uts, BigDecimal uas,
            BigDecimal nilaiAkhir, String predikat, String catatan, LocalDateTime updatedAt
    ) {}

    public record SaveNilaiRequest(
            @NotBlank String siswaNis,
            @NotNull Long mapelId,
            @NotBlank @Size(max = 20) String semester,
            @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal tugas,
            @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal uts,
            @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal uas,
            @Size(max = 150) String catatan
    ) {}

    public record PresensiSiswaDetail(
            Long id, LocalDate tanggal, String hari, String jamMulai, String namaMapel,
            String namaGuru, String status, String keterangan
    ) {}

    public record SkView(
            Long id, String nomorSk, String siswaNis, String namaSiswa,
            String namaWaliKelas, String jenjang, String kelas,
            Integer jumlahAlpa, String jenisSk, LocalDate tanggalTerbit,
            String catatan, String statusSk
    ) {}

    public record RekapWaliSiswa(
            String nis, String nama, String jenisKelamin, String namaWali, String noHpWali,
            long hadir, long sakit, long izin, long alpa,
            boolean perluSk, long jumlahSk
    ) {}

    public record TerbitkanSkRequest(
            @NotBlank String siswaNis,
            @Size(max = 50) String jenisSk,
            @Size(max = 1000) String catatan
    ) {}

    public record UpdateStatusSkRequest(
            @NotNull SuratPeringatanSk.StatusSk statusSk
    ) {}

    // ===== ENDPOINT GURU =====

    @GetMapping("/guru/jadwal")
    public ResponseEntity<?> getJadwalGuru(Authentication auth) {
        Guru guru = getLoggedGuru(auth);
        if (guru == null) return notLinked("Akun belum terhubung ke data guru.");
        List<JadwalPelajaran> list = jadwalRepository.findByGuruId(guru.getId());
        return ResponseEntity.ok(toJadwalViews(list));
    }

    @GetMapping("/guru/siswa")
    public ResponseEntity<?> getSiswaKelas(
            Authentication auth,
            @RequestParam String jenjang,
            @RequestParam String kelas
    ) {
        Guru guru = getLoggedGuru(auth);
        if (guru == null) return notLinked("Akun belum terhubung ke data guru.");
        if (!canAccessClass(guru.getId(), jenjang, kelas)) {
            return forbidden("Anda tidak mengajar atau bukan wali kelas untuk " + jenjang + " " + kelas + ".");
        }
        List<SiswaRingkas> list = siswaRepository
                .findByJenjangAndKelasAndStatusAktifTrueOrderByNamaAsc(jenjang, kelas)
                .stream()
                .map(s -> new SiswaRingkas(s.getNis(), s.getNama(), s.getJenisKelamin(), s.getJenjang(), s.getKelas()))
                .toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/guru/presensi")
    public ResponseEntity<?> getPresensiJadwal(
            Authentication auth,
            @RequestParam Long jadwalId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal
    ) {
        Guru guru = getLoggedGuru(auth);
        if (guru == null) return notLinked("Akun belum terhubung ke data guru.");
        JadwalPelajaran jadwal = jadwalRepository.findById(jadwalId).orElse(null);
        if (jadwal == null) return notFound("Jadwal tidak ditemukan.");
        if (!jadwal.getGuruId().equals(guru.getId())) return forbidden("Jadwal ini bukan jadwal mengajar Anda.");

        List<Siswa> siswaList = siswaRepository
                .findByJenjangAndKelasAndStatusAktifTrueOrderByNamaAsc(jadwal.getJenjang(), jadwal.getKelas());
        Map<String, Presensi> byNis = presensiRepository.findByJadwalIdAndTanggal(jadwalId, tanggal).stream()
                .collect(Collectors.toMap(Presensi::getSiswaNis, Function.identity(), (a, b) -> b));

        List<PresensiEntry> rows = siswaList.stream().map(s -> {
            Presensi p = byNis.get(s.getNis());
            return new PresensiEntry(
                    s.getNis(), s.getNama(), s.getJenisKelamin(),
                    p != null ? p.getStatus().name() : "HADIR",
                    p != null && p.getKeterangan() != null ? p.getKeterangan() : ""
            );
        }).toList();

        return ResponseEntity.ok(Map.of(
                "sudahTercatat", !byNis.isEmpty(),
                "tanggal", tanggal.toString(),
                "rows", rows
        ));
    }

    @PostMapping("/guru/presensi")
    @Transactional
    public ResponseEntity<?> savePresensi(Authentication auth, @Valid @RequestBody SavePresensiRequest request) {
        Guru guru = getLoggedGuru(auth);
        if (guru == null) return notLinked("Akun belum terhubung ke data guru.");
        JadwalPelajaran jadwal = jadwalRepository.findById(request.jadwalId()).orElse(null);
        if (jadwal == null) return notFound("Jadwal tidak ditemukan.");
        if (!jadwal.getGuruId().equals(guru.getId())) return forbidden("Anda tidak boleh mencatat presensi di jadwal guru lain.");

        int saved = 0;
        for (PresensiItemRequest item : request.items()) {
            Presensi p = presensiRepository
                    .findByJadwalIdAndSiswaNisAndTanggal(jadwal.getId(), item.siswaNis(), request.tanggal())
                    .orElseGet(() -> Presensi.builder()
                            .jadwalId(jadwal.getId())
                            .siswaNis(item.siswaNis())
                            .tanggal(request.tanggal())
                            .build());
            p.setStatus(item.status());
            p.setKeterangan(blankToNull(item.keterangan()));
            p.setDicatatOlehGuruId(guru.getId());
            presensiRepository.save(p);
            saved++;
        }

        return ResponseEntity.ok(Map.of(
                "message", "Presensi tanggal " + request.tanggal() + " berhasil disimpan (" + saved + " siswa)."
        ));
    }

    @GetMapping("/guru/nilai")
    public ResponseEntity<?> getNilaiKelas(
            Authentication auth,
            @RequestParam Long mapelId,
            @RequestParam String jenjang,
            @RequestParam String kelas,
            @RequestParam String semester
    ) {
        Guru guru = getLoggedGuru(auth);
        if (guru == null) return notLinked("Akun belum terhubung ke data guru.");
        boolean teaches = jadwalRepository.existsByGuruIdAndMapelIdAndJenjangAndKelas(guru.getId(), mapelId, jenjang, kelas);
        boolean isWali = waliKelasRepository.existsByGuruIdAndJenjangAndKelas(guru.getId(), jenjang, kelas);
        if (!teaches && !isWali) return forbidden("Anda tidak memiliki akses nilai untuk mapel/kelas tersebut.");

        MataPelajaran mapel = mapelRepository.findById(mapelId).orElse(null);
        if (mapel == null) return notFound("Mata pelajaran tidak ditemukan.");

        List<Siswa> siswaList = siswaRepository
                .findByJenjangAndKelasAndStatusAktifTrueOrderByNamaAsc(jenjang, kelas);
        List<String> nisList = siswaList.stream().map(Siswa::getNis).toList();
        Map<String, Nilai> nilaiByNis = nisList.isEmpty() ? Map.of()
                : nilaiRepository.findByMapelIdAndSemesterAndSiswaNisIn(mapelId, semester, nisList).stream()
                        .collect(Collectors.toMap(Nilai::getSiswaNis, Function.identity(), (a, b) -> b));

        List<NilaiView> rows = siswaList.stream().map(s -> {
            Nilai n = nilaiByNis.get(s.getNis());
            return new NilaiView(
                    s.getNis(), s.getNama(), mapel.getId(), mapel.getKode(), mapel.getNamaMapel(),
                    mapel.getKkm(), semester,
                    n != null ? n.getTugas() : null,
                    n != null ? n.getUts() : null,
                    n != null ? n.getUas() : null,
                    n != null ? n.getNilaiAkhir() : null,
                    n != null ? n.getPredikat() : null,
                    n != null ? n.getCatatan() : "",
                    n != null ? n.getUpdatedAt() : null
            );
        }).toList();

        return ResponseEntity.ok(rows);
    }

    @PostMapping("/guru/nilai")
    @Transactional
    public ResponseEntity<?> saveNilai(Authentication auth, @Valid @RequestBody SaveNilaiRequest request) {
        Guru guru = getLoggedGuru(auth);
        if (guru == null) return notLinked("Akun belum terhubung ke data guru.");
        Siswa siswa = siswaRepository.findById(request.siswaNis()).orElse(null);
        if (siswa == null) return notFound("Siswa tidak ditemukan.");
        if (!jadwalRepository.existsByGuruIdAndMapelIdAndJenjangAndKelas(
                guru.getId(), request.mapelId(), siswa.getJenjang(), siswa.getKelas())) {
            return forbidden("Anda tidak mengajar mata pelajaran ini di kelas " + siswa.getJenjang() + " " + siswa.getKelas() + ".");
        }
        MataPelajaran mapel = mapelRepository.findById(request.mapelId()).orElse(null);
        if (mapel == null) return notFound("Mata pelajaran tidak ditemukan.");

        BigDecimal akhir = hitungNilaiAkhir(request.tugas(), request.uts(), request.uas());
        String predikat = tentukanPredikat(akhir);

        Nilai nilai = nilaiRepository
                .findBySiswaNisAndMapelIdAndSemester(siswa.getNis(), mapel.getId(), request.semester().trim())
                .orElseGet(() -> Nilai.builder()
                        .siswaNis(siswa.getNis())
                        .mapelId(mapel.getId())
                        .semester(request.semester().trim())
                        .build());

        nilai.setGuruId(guru.getId());
        nilai.setTugas(request.tugas().setScale(2, RoundingMode.HALF_UP));
        nilai.setUts(request.uts().setScale(2, RoundingMode.HALF_UP));
        nilai.setUas(request.uas().setScale(2, RoundingMode.HALF_UP));
        nilai.setNilaiAkhir(akhir);
        nilai.setPredikat(predikat);
        nilai.setCatatan(blankToNull(request.catatan()));
        nilai = nilaiRepository.save(nilai);

        return ResponseEntity.ok(new NilaiView(
                siswa.getNis(), siswa.getNama(), mapel.getId(), mapel.getKode(), mapel.getNamaMapel(),
                mapel.getKkm(), nilai.getSemester(), nilai.getTugas(), nilai.getUts(), nilai.getUas(),
                nilai.getNilaiAkhir(), nilai.getPredikat(), nilai.getCatatan(), nilai.getUpdatedAt()
        ));
    }

    @GetMapping("/guru/wali-kelas/rekap")
    public ResponseEntity<?> getRekapWaliKelas(Authentication auth) {
        Guru guru = getLoggedGuru(auth);
        if (guru == null) return notLinked("Akun belum terhubung ke data guru.");

        WaliKelas wk = waliKelasRepository.findByGuruId(guru.getId()).orElse(null);
        if (wk == null) {
            return ResponseEntity.ok(Map.of("isWaliKelas", false));
        }

        List<Siswa> siswaList = siswaRepository
                .findByJenjangAndKelasAndStatusAktifTrueOrderByNamaAsc(wk.getJenjang(), wk.getKelas());
        List<String> nisList = siswaList.stream().map(Siswa::getNis).toList();
        Map<String, String> namaByNis = siswaList.stream()
                .collect(Collectors.toMap(Siswa::getNis, Siswa::getNama));

        Map<String, Map<Presensi.StatusPresensi, Long>> countsByNis = new HashMap<>();
        if (!nisList.isEmpty()) {
            for (Presensi p : presensiRepository.findBySiswaNisIn(nisList)) {
                countsByNis
                        .computeIfAbsent(p.getSiswaNis(), k -> new EnumMap<>(Presensi.StatusPresensi.class))
                        .merge(p.getStatus(), 1L, Long::sum);
            }
        }

        List<SuratPeringatanSk> skEntities = skRepository
                .findByJenjangAndKelasOrderByTanggalTerbitDescIdDesc(wk.getJenjang(), wk.getKelas());
        Map<String, Long> skCountByNis = skEntities.stream()
                .collect(Collectors.groupingBy(SuratPeringatanSk::getSiswaNis, Collectors.counting()));

        List<RekapWaliSiswa> rekap = siswaList.stream().map(s -> {
            Map<Presensi.StatusPresensi, Long> c = countsByNis.getOrDefault(s.getNis(), Map.of());
            long alpa = c.getOrDefault(Presensi.StatusPresensi.ALPA, 0L);
            return new RekapWaliSiswa(
                    s.getNis(), s.getNama(), s.getJenisKelamin(), s.getNamaWali(), s.getNoHpWali(),
                    c.getOrDefault(Presensi.StatusPresensi.HADIR, 0L),
                    c.getOrDefault(Presensi.StatusPresensi.SAKIT, 0L),
                    c.getOrDefault(Presensi.StatusPresensi.IZIN, 0L),
                    alpa,
                    alpa > 3,
                    skCountByNis.getOrDefault(s.getNis(), 0L)
            );
        }).sorted(Comparator.comparingLong(RekapWaliSiswa::alpa).reversed()
                .thenComparing(RekapWaliSiswa::nama)).toList();

        long jumlahPerluSk = rekap.stream().filter(RekapWaliSiswa::perluSk).count();

        List<SkView> skList = skEntities.stream().map(sk -> new SkView(
                sk.getId(), sk.getNomorSk(), sk.getSiswaNis(),
                namaByNis.getOrDefault(sk.getSiswaNis(), sk.getSiswaNis()),
                guru.getNamaLengkap(), sk.getJenjang(), sk.getKelas(),
                sk.getJumlahAlpa(), sk.getJenisSk(), sk.getTanggalTerbit(),
                sk.getCatatan(), sk.getStatusSk().name()
        )).toList();

        return ResponseEntity.ok(Map.of(
                "isWaliKelas", true,
                "jenjang", wk.getJenjang(),
                "kelas", wk.getKelas(),
                "tahunAjaran", wk.getTahunAjaran(),
                "namaWaliKelas", guru.getNamaLengkap(),
                "totalSiswa", siswaList.size(),
                "jumlahPerluSk", jumlahPerluSk,
                "rekap", rekap,
                "skList", skList
        ));
    }

    @PostMapping("/guru/wali-kelas/sk")
    @Transactional
    public ResponseEntity<?> terbitkanSk(Authentication auth, @Valid @RequestBody TerbitkanSkRequest request) {
        Guru guru = getLoggedGuru(auth);
        if (guru == null) return notLinked("Akun belum terhubung ke data guru.");
        WaliKelas wk = waliKelasRepository.findByGuruId(guru.getId()).orElse(null);
        if (wk == null) return forbidden("Hanya wali kelas yang dapat menerbitkan SK.");

        Siswa siswa = siswaRepository.findById(request.siswaNis()).orElse(null);
        if (siswa == null) return notFound("Siswa tidak ditemukan.");
        if (!wk.getJenjang().equals(siswa.getJenjang()) || !wk.getKelas().equals(siswa.getKelas())) {
            return forbidden("Siswa ini bukan bagian dari kelas perwalian Anda.");
        }

        long jumlahAlpa = presensiRepository.countBySiswaNisAndStatus(siswa.getNis(), Presensi.StatusPresensi.ALPA);
        if (jumlahAlpa <= 3) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "SK hanya dapat diterbitkan untuk siswa dengan Alpa lebih dari 3 (saat ini: " + jumlahAlpa + ")."
            ));
        }

        LocalDate today = LocalDate.now();
        String nomorSk = generateNomorSk(today);
        String jenis = blankToNull(request.jenisSk());
        if (jenis == null) jenis = "SP1_PERINGATAN_ALPA";
        String catatan = blankToNull(request.catatan());
        if (catatan == null) {
            catatan = "Peringatan resmi atas ketidakhadiran tanpa keterangan (Alpa) sebanyak "
                    + jumlahAlpa + " kali. Wali murid dimohon berkoordinasi dengan wali kelas.";
        }

        SuratPeringatanSk sk = skRepository.save(SuratPeringatanSk.builder()
                .nomorSk(nomorSk)
                .siswaNis(siswa.getNis())
                .diterbitkanOlehGuruId(guru.getId())
                .jenjang(wk.getJenjang())
                .kelas(wk.getKelas())
                .jumlahAlpa((int) jumlahAlpa)
                .jenisSk(jenis)
                .tanggalTerbit(today)
                .catatan(catatan)
                .statusSk(SuratPeringatanSk.StatusSk.TERBIT)
                .build());

        return ResponseEntity.status(HttpStatus.CREATED).body(new SkView(
                sk.getId(), sk.getNomorSk(), sk.getSiswaNis(), siswa.getNama(),
                guru.getNamaLengkap(), sk.getJenjang(), sk.getKelas(),
                sk.getJumlahAlpa(), sk.getJenisSk(), sk.getTanggalTerbit(),
                sk.getCatatan(), sk.getStatusSk().name()
        ));
    }

    @PatchMapping("/guru/wali-kelas/sk/{id}/status")
    public ResponseEntity<?> updateStatusSk(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusSkRequest request
    ) {
        Guru guru = getLoggedGuru(auth);
        if (guru == null) return notLinked("Akun belum terhubung ke data guru.");
        SuratPeringatanSk sk = skRepository.findById(id).orElse(null);
        if (sk == null) return notFound("Data SK tidak ditemukan.");
        if (!sk.getDiterbitkanOlehGuruId().equals(guru.getId())) {
            return forbidden("Anda tidak memiliki akses mengubah SK ini.");
        }
        sk.setStatusSk(request.statusSk());
        skRepository.save(sk);
        return ResponseEntity.ok(Map.of("message", "Status SK diperbarui menjadi " + request.statusSk().name() + "."));
    }

    // ===== ENDPOINT SISWA =====

    @GetMapping("/siswa/jadwal")
    public ResponseEntity<?> getJadwalSiswa(Authentication auth) {
        Siswa siswa = getLoggedSiswa(auth);
        if (siswa == null) return notLinked("Akun belum terhubung ke data siswa.");
        List<JadwalPelajaran> list = jadwalRepository.findByJenjangAndKelas(siswa.getJenjang(), siswa.getKelas());
        return ResponseEntity.ok(toJadwalViews(list));
    }

    @GetMapping("/siswa/presensi")
    public ResponseEntity<?> getPresensiSiswa(Authentication auth) {
        Siswa siswa = getLoggedSiswa(auth);
        if (siswa == null) return notLinked("Akun belum terhubung ke data siswa.");

        List<Presensi> list = presensiRepository.findBySiswaNisOrderByTanggalDesc(siswa.getNis());
        Map<Long, JadwalPelajaran> jadwalById = jadwalRepository.findAll().stream()
                .collect(Collectors.toMap(JadwalPelajaran::getId, Function.identity()));
        Map<Long, MataPelajaran> mapelById = mapelRepository.findAll().stream()
                .collect(Collectors.toMap(MataPelajaran::getId, Function.identity()));
        Map<Long, Guru> guruById = guruRepository.findAll().stream()
                .collect(Collectors.toMap(Guru::getId, Function.identity()));

        long hadir = 0, sakit = 0, izin = 0, alpa = 0;
        List<PresensiSiswaDetail> detail = new ArrayList<>();
        for (Presensi p : list) {
            switch (p.getStatus()) {
                case HADIR -> hadir++;
                case SAKIT -> sakit++;
                case IZIN -> izin++;
                case ALPA -> alpa++;
            }
            JadwalPelajaran j = jadwalById.get(p.getJadwalId());
            MataPelajaran m = j != null ? mapelById.get(j.getMapelId()) : null;
            Guru g = j != null ? guruById.get(j.getGuruId()) : null;
            detail.add(new PresensiSiswaDetail(
                    p.getId(), p.getTanggal(),
                    j != null ? j.getHari().name() : "-",
                    j != null ? j.getJamMulai().toString().substring(0, 5) : "-",
                    m != null ? m.getNamaMapel() : "-",
                    g != null ? g.getNamaLengkap() : "-",
                    p.getStatus().name(),
                    p.getKeterangan() != null ? p.getKeterangan() : "-"
            ));
        }

        return ResponseEntity.ok(Map.of(
                "ringkasan", Map.of(
                        "hadir", hadir, "sakit", sakit, "izin", izin, "alpa", alpa,
                        "totalPertemuan", list.size(),
                        "peringatanAlpa", alpa > 3
                ),
                "riwayat", detail
        ));
    }

    @GetMapping("/siswa/nilai")
    public ResponseEntity<?> getNilaiSiswa(Authentication auth) {
        Siswa siswa = getLoggedSiswa(auth);
        if (siswa == null) return notLinked("Akun belum terhubung ke data siswa.");

        Map<Long, MataPelajaran> mapelById = mapelRepository.findAll().stream()
                .collect(Collectors.toMap(MataPelajaran::getId, Function.identity()));

        List<NilaiView> list = nilaiRepository.findBySiswaNisOrderBySemesterDescMapelIdAsc(siswa.getNis()).stream()
                .map(n -> {
                    MataPelajaran m = mapelById.get(n.getMapelId());
                    return new NilaiView(
                            siswa.getNis(), siswa.getNama(), n.getMapelId(),
                            m != null ? m.getKode() : "-",
                            m != null ? m.getNamaMapel() : "-",
                            m != null ? m.getKkm() : 75,
                            n.getSemester(), n.getTugas(), n.getUts(), n.getUas(),
                            n.getNilaiAkhir(), n.getPredikat(),
                            n.getCatatan() != null ? n.getCatatan() : "-",
                            n.getUpdatedAt()
                    );
                }).toList();

        return ResponseEntity.ok(list);
    }

    @GetMapping("/siswa/sk")
    public ResponseEntity<?> getSkSiswa(Authentication auth) {
        Siswa siswa = getLoggedSiswa(auth);
        if (siswa == null) return notLinked("Akun belum terhubung ke data siswa.");

        Map<Long, Guru> guruById = guruRepository.findAll().stream()
                .collect(Collectors.toMap(Guru::getId, Function.identity()));

        List<SkView> list = skRepository.findBySiswaNisOrderByTanggalTerbitDescIdDesc(siswa.getNis()).stream()
                .map(sk -> {
                    Guru g = guruById.get(sk.getDiterbitkanOlehGuruId());
                    return new SkView(
                            sk.getId(), sk.getNomorSk(), sk.getSiswaNis(), siswa.getNama(),
                            g != null ? g.getNamaLengkap() : "-",
                            sk.getJenjang(), sk.getKelas(), sk.getJumlahAlpa(),
                            sk.getJenisSk(), sk.getTanggalTerbit(),
                            sk.getCatatan(), sk.getStatusSk().name()
                    );
                }).toList();

        return ResponseEntity.ok(list);
    }

    // ===== HELPER =====

    private Guru getLoggedGuru(Authentication auth) {
        User u = userRepository.findByUsername(auth.getName()).orElseThrow();
        if (u.getGuruId() == null) return null;
        return guruRepository.findById(u.getGuruId()).orElse(null);
    }

    private Siswa getLoggedSiswa(Authentication auth) {
        User u = userRepository.findByUsername(auth.getName()).orElseThrow();
        if (u.getSiswaNis() == null) return null;
        return siswaRepository.findById(u.getSiswaNis()).orElse(null);
    }

    private boolean canAccessClass(Long guruId, String jenjang, String kelas) {
        return jadwalRepository.existsByGuruIdAndJenjangAndKelas(guruId, jenjang, kelas)
                || waliKelasRepository.existsByGuruIdAndJenjangAndKelas(guruId, jenjang, kelas);
    }

    private List<JadwalView> toJadwalViews(List<JadwalPelajaran> list) {
        Map<Long, MataPelajaran> mapelById = mapelRepository.findAll().stream()
                .collect(Collectors.toMap(MataPelajaran::getId, Function.identity()));
        Map<Long, Guru> guruById = guruRepository.findAll().stream()
                .collect(Collectors.toMap(Guru::getId, Function.identity()));

        return list.stream()
                .sorted(Comparator.comparingInt((JadwalPelajaran j) -> j.getHari().ordinal())
                        .thenComparing(JadwalPelajaran::getJamMulai))
                .map(j -> {
                    MataPelajaran m = mapelById.get(j.getMapelId());
                    Guru g = guruById.get(j.getGuruId());
                    return new JadwalView(
                            j.getId(), j.getMapelId(),
                            m != null ? m.getKode() : "-",
                            m != null ? m.getNamaMapel() : "-",
                            j.getGuruId(),
                            g != null ? g.getNamaLengkap() : "-",
                            j.getJenjang(), j.getKelas(),
                            j.getHari().name(),
                            j.getJamMulai().toString().substring(0, 5),
                            j.getJamSelesai().toString().substring(0, 5),
                            j.getRuangan() != null ? j.getRuangan() : "-",
                            j.getSemester()
                    );
                }).toList();
    }

    private BigDecimal hitungNilaiAkhir(BigDecimal tugas, BigDecimal uts, BigDecimal uas) {
        return tugas.multiply(BOBOT_TUGAS)
                .add(uts.multiply(BOBOT_UTS))
                .add(uas.multiply(BOBOT_UAS))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private String tentukanPredikat(BigDecimal akhir) {
        if (akhir.compareTo(new BigDecimal("90")) >= 0) return "A";
        if (akhir.compareTo(new BigDecimal("80")) >= 0) return "B";
        if (akhir.compareTo(new BigDecimal("70")) >= 0) return "C";
        return "D";
    }

    private String generateNomorSk(LocalDate date) {
        String ym = date.format(DateTimeFormatter.ofPattern("yyyyMM"));
        int seq = 1;
        String candidate;
        do {
            candidate = String.format("SK-ALPA-%s-%03d", ym, seq++);
        } while (skRepository.existsByNomorSk(candidate));
        return candidate;
    }

    private String blankToNull(String val) {
        return (val == null || val.trim().isEmpty()) ? null : val.trim();
    }

    private ResponseEntity<?> notLinked(String msg) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", msg));
    }

    private ResponseEntity<?> notFound(String msg) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", msg));
    }

    private ResponseEntity<?> forbidden(String msg) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", msg));
    }
}