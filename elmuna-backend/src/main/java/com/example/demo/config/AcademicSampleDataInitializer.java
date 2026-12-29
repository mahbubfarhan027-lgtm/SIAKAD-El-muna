package com.example.demo.config;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AcademicSampleDataInitializer implements CommandLineRunner {

    private static final String JENJANG = "SMP";
    private static final String KELAS = "7A";
    private static final String SEMESTER = "Ganjil 2026/2027";
    private static final String TAHUN_AJARAN = "2026/2027";

    private final SiswaRepository siswaRepository;
    private final GuruRepository guruRepository;
    private final UserRepository userRepository;
    private final MataPelajaranRepository mapelRepository;
    private final WaliKelasRepository waliKelasRepository;
    private final JadwalPelajaranRepository jadwalRepository;
    private final PresensiRepository presensiRepository;
    private final NilaiRepository nilaiRepository;
    private final PasswordEncoder passwordEncoder;

    private record SiswaSeed(String nis, String nama, String jk, String wali, String hp) {}
    private record GuruSeed(String nip, String nama, String email, String hp, Guru.JenisKelamin jk, String bidang) {}

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Pastikan total 23 siswa di SMP 7A (2026001 A. Fauzi sudah ada + 22 siswa baru)
        List<SiswaSeed> siswaList = List.of(
                new SiswaSeed("2026002", "Aditya Pratama", "L", "Bpk. Hendra Wijaya", "081230000002"),
                new SiswaSeed("2026003", "Ahmad Rasyid", "L", "Bpk. Sulaiman", "081230000003"),
                new SiswaSeed("2026004", "Aisyah Putri Rahma", "P", "Ibu Kartika Sari", "081230000004"),
                new SiswaSeed("2026005", "Alif Maulana", "L", "Bpk. Zainal Abidin", "081230000005"),
                new SiswaSeed("2026006", "Anisa Azzahra", "P", "Ibu Fitriani", "081230000006"),
                new SiswaSeed("2026007", "Bagas Saputra", "L", "Bpk. Joko Santoso", "081230000007"),
                new SiswaSeed("2026008", "Citra Kirana Dewi", "P", "Ibu Ratna Wati", "081230000008"),
                new SiswaSeed("2026009", "Daffa Nugroho", "L", "Bpk. Agus Nugroho", "081230000009"),
                new SiswaSeed("2026010", "Dewi Sartika", "P", "Ibu Sri Mulyani", "081230000010"),
                new SiswaSeed("2026011", "Dimas Arya Putra", "L", "Bpk. Bambang Sutrisno", "081230000011"),
                new SiswaSeed("2026012", "Fajar Kurniawan", "L", "Bpk. Slamet Riyadi", "081230000012"),
                new SiswaSeed("2026013", "Farhana Nuraini", "P", "Ibu Hidayati", "081230000013"),
                new SiswaSeed("2026014", "Galang Ramadhan", "L", "Bpk. Wahyu Hidayat", "081230000014"),
                new SiswaSeed("2026015", "Hanifa Salsabila", "P", "Ibu Nurhayati", "081230000015"),
                new SiswaSeed("2026016", "Ilham Firmansyah", "L", "Bpk. Rudi Hartono", "081230000016"),
                new SiswaSeed("2026017", "Kayla Nafisa", "P", "Ibu Yulianti", "081230000017"),
                new SiswaSeed("2026018", "Muhammad Iqbal", "L", "Bpk. Arif Rahman", "081230000018"),
                new SiswaSeed("2026019", "Nabila Khairunnisa", "P", "Ibu Siti Aminah", "081230000019"),
                new SiswaSeed("2026020", "Rafa Alfarizi", "L", "Bpk. Dedi Kurnia", "081230000020"),
                new SiswaSeed("2026021", "Salma Aulia", "P", "Ibu Lina Marlina", "081230000021"),
                new SiswaSeed("2026022", "Syifa Az-Zahra", "P", "Ibu Wulan Dari", "081230000022"),
                new SiswaSeed("2026023", "Zahra Maharani", "P", "Bpk. Eko Prasetyo", "081230000023")
        );

        for (SiswaSeed s : siswaList) {
            if (!siswaRepository.existsById(s.nis())) {
                Siswa siswa = new Siswa();
                siswa.setNis(s.nis());
                siswa.setNama(s.nama());
                siswa.setJenjang(JENJANG);
                siswa.setKelas(KELAS);
                siswa.setJenisKelamin(s.jk());
                siswa.setNamaWali(s.wali());
                siswa.setNoHpWali(s.hp());
                siswa.setStatusAktif(true);
                siswaRepository.save(siswa);
            }
            ensureSiswaAccount(s.nis());
        }
        ensureSiswaAccount("2026001");

        // 2. Pastikan 6 guru ada (Budi Santoso dipertahankan jika sudah ada)
        Map<String, Guru> guruByKode = new HashMap<>();
        guruByKode.put("MTK", ensureGuru(new GuruSeed(
                "198705122020011001", "Budi Santoso, S.Pd.", "budi.santoso@elmuna.sch.id",
                "081234567890", Guru.JenisKelamin.L, "Matematika"
        )));
        guruByKode.put("BIN", ensureGuru(new GuruSeed(
                "198903182021022002", "Siti Rahmawati, S.Pd.", "siti.rahmawati@elmuna.sch.id",
                "081234567891", Guru.JenisKelamin.P, "Bahasa Indonesia"
        )));
        guruByKode.put("BIG", ensureGuru(new GuruSeed(
                "198508102019011003", "Ahmad Hidayat, M.Pd.", "ahmad.hidayat@elmuna.sch.id",
                "081234567892", Guru.JenisKelamin.L, "Bahasa Inggris"
        )));
        guruByKode.put("IPA", ensureGuru(new GuruSeed(
                "199106252022032004", "Dewi Lestari, S.Si.", "dewi.lestari@elmuna.sch.id",
                "081234567893", Guru.JenisKelamin.P, "Ilmu Pengetahuan Alam"
        )));
        guruByKode.put("IPS", ensureGuru(new GuruSeed(
                "199301142023011005", "Rizky Pratama, S.Pd.", "rizky.pratama@elmuna.sch.id",
                "081234567894", Guru.JenisKelamin.L, "Ilmu Pengetahuan Sosial"
        )));
        guruByKode.put("PAI", ensureGuru(new GuruSeed(
                "199011092021012006", "Nurul Hidayah, S.Pd.I.", "nurul.hidayah@elmuna.sch.id",
                "081234567895", Guru.JenisKelamin.P, "Pendidikan Agama Islam"
        )));

        // 3. Mata Pelajaran
        Map<String, MataPelajaran> mapelByKode = new HashMap<>();
        mapelByKode.put("MTK", ensureMapel("MTK", "Matematika", 75));
        mapelByKode.put("BIN", ensureMapel("BIN", "Bahasa Indonesia", 75));
        mapelByKode.put("BIG", ensureMapel("BIG", "Bahasa Inggris", 75));
        mapelByKode.put("IPA", ensureMapel("IPA", "Ilmu Pengetahuan Alam", 75));
        mapelByKode.put("IPS", ensureMapel("IPS", "Ilmu Pengetahuan Sosial", 75));
        mapelByKode.put("PAI", ensureMapel("PAI", "Pendidikan Agama Islam", 75));

        // 4. Tunjuk Budi Santoso, S.Pd. sebagai Wali Kelas SMP 7A
        Guru waliGuru = guruByKode.get("MTK");
        if (waliKelasRepository.findByJenjangAndKelasAndTahunAjaran(JENJANG, KELAS, TAHUN_AJARAN).isEmpty()
                && waliKelasRepository.findByGuruId(waliGuru.getId()).isEmpty()) {
            waliKelasRepository.save(WaliKelas.builder()
                    .guruId(waliGuru.getId())
                    .jenjang(JENJANG)
                    .kelas(KELAS)
                    .tahunAjaran(TAHUN_AJARAN)
                    .build());
        }

        // 5. Jadwal Pelajaran SMP 7A (Senin - Jumat)
        if (jadwalRepository.count() == 0) {
            seedJadwal(mapelByKode.get("MTK"), guruByKode.get("MTK"), JadwalPelajaran.Hari.SENIN, "07:00", "08:30");
            seedJadwal(mapelByKode.get("BIN"), guruByKode.get("BIN"), JadwalPelajaran.Hari.SENIN, "08:30", "10:00");
            seedJadwal(mapelByKode.get("IPA"), guruByKode.get("IPA"), JadwalPelajaran.Hari.SENIN, "10:15", "11:45");

            seedJadwal(mapelByKode.get("BIG"), guruByKode.get("BIG"), JadwalPelajaran.Hari.SELASA, "07:00", "08:30");
            seedJadwal(mapelByKode.get("IPS"), guruByKode.get("IPS"), JadwalPelajaran.Hari.SELASA, "08:30", "10:00");
            seedJadwal(mapelByKode.get("PAI"), guruByKode.get("PAI"), JadwalPelajaran.Hari.SELASA, "10:15", "11:45");

            seedJadwal(mapelByKode.get("MTK"), guruByKode.get("MTK"), JadwalPelajaran.Hari.RABU, "07:00", "08:30");
            seedJadwal(mapelByKode.get("IPA"), guruByKode.get("IPA"), JadwalPelajaran.Hari.RABU, "08:30", "10:00");

            seedJadwal(mapelByKode.get("BIN"), guruByKode.get("BIN"), JadwalPelajaran.Hari.KAMIS, "07:00", "08:30");
            seedJadwal(mapelByKode.get("BIG"), guruByKode.get("BIG"), JadwalPelajaran.Hari.KAMIS, "08:30", "10:00");

            seedJadwal(mapelByKode.get("IPS"), guruByKode.get("IPS"), JadwalPelajaran.Hari.JUMAT, "07:00", "08:30");
            seedJadwal(mapelByKode.get("PAI"), guruByKode.get("PAI"), JadwalPelajaran.Hari.JUMAT, "08:30", "10:00");
        }

        // 6. Sampel Presensi (6 pertemuan Matematika Desember 2026)
        if (presensiRepository.count() == 0) {
            Long mtkId = mapelByKode.get("MTK").getId();
            List<JadwalPelajaran> mtkJadwal = jadwalRepository.findByGuruId(waliGuru.getId()).stream()
                    .filter(j -> j.getMapelId().equals(mtkId))
                    .toList();
            JadwalPelajaran seninMtk = mtkJadwal.stream()
                    .filter(j -> j.getHari() == JadwalPelajaran.Hari.SENIN).findFirst().orElseThrow();
            JadwalPelajaran rabuMtk = mtkJadwal.stream()
                    .filter(j -> j.getHari() == JadwalPelajaran.Hari.RABU).findFirst().orElseThrow();

            var sesi = List.of(
                    Map.entry(seninMtk, LocalDate.of(2026, 12, 7)),
                    Map.entry(rabuMtk, LocalDate.of(2026, 12, 9)),
                    Map.entry(seninMtk, LocalDate.of(2026, 12, 14)),
                    Map.entry(rabuMtk, LocalDate.of(2026, 12, 16)),
                    Map.entry(seninMtk, LocalDate.of(2026, 12, 21)),
                    Map.entry(rabuMtk, LocalDate.of(2026, 12, 23))
            );

            // Daftar tanggal ALPA untuk menguji peringatan SK (> 3) dan pembanding (= 3)
            Map<String, Set<LocalDate>> alpaDates = Map.of(
                    "2026003", Set.of(LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 9),
                            LocalDate.of(2026, 12, 16), LocalDate.of(2026, 12, 23)), // 4 A -> PERLU SK
                    "2026007", Set.of(LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 9),
                            LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 21),
                            LocalDate.of(2026, 12, 23)), // 5 A -> PERLU SK
                    "2026014", Set.of(LocalDate.of(2026, 12, 9), LocalDate.of(2026, 12, 14),
                            LocalDate.of(2026, 12, 16), LocalDate.of(2026, 12, 21)), // 4 A -> PERLU SK
                    "2026011", Set.of(LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 14),
                            LocalDate.of(2026, 12, 23)), // 3 A -> BELUM > 3
                    "2026018", Set.of(LocalDate.of(2026, 12, 21)) // 1 A
            );

            List<Siswa> semuaSiswa7A = siswaRepository
                    .findByJenjangAndKelasAndStatusAktifTrueOrderByNamaAsc(JENJANG, KELAS);

            for (Map.Entry<JadwalPelajaran, LocalDate> s : sesi) {
                LocalDate tgl = s.getValue();
                for (Siswa siswa : semuaSiswa7A) {
                    Presensi.StatusPresensi status = Presensi.StatusPresensi.HADIR;
                    String ket = null;

                    if (alpaDates.getOrDefault(siswa.getNis(), Set.of()).contains(tgl)) {
                        status = Presensi.StatusPresensi.ALPA;
                        ket = "Tanpa keterangan";
                    } else if ("2026001".equals(siswa.getNis()) && tgl.equals(LocalDate.of(2026, 12, 14))) {
                        status = Presensi.StatusPresensi.IZIN;
                        ket = "Acara keluarga";
                    } else if ("2026014".equals(siswa.getNis()) && tgl.equals(LocalDate.of(2026, 12, 7))) {
                        status = Presensi.StatusPresensi.IZIN;
                        ket = "Surat izin wali";
                    } else if ("2026004".equals(siswa.getNis()) && tgl.equals(LocalDate.of(2026, 12, 16))) {
                        status = Presensi.StatusPresensi.SAKIT;
                        ket = "Demam";
                    } else if ("2026018".equals(siswa.getNis()) && tgl.equals(LocalDate.of(2026, 12, 9))) {
                        status = Presensi.StatusPresensi.SAKIT;
                        ket = "Surat dokter";
                    }

                    presensiRepository.save(Presensi.builder()
                            .jadwalId(s.getKey().getId())
                            .siswaNis(siswa.getNis())
                            .tanggal(tgl)
                            .status(status)
                            .keterangan(ket)
                            .dicatatOlehGuruId(waliGuru.getId())
                            .build());
                }
            }
        }

        // 7. Sampel Nilai Awal (MTK untuk 23 siswa + semua mapel untuk A. Fauzi 2026001)
        if (nilaiRepository.count() == 0) {
            List<Siswa> semuaSiswa7A = siswaRepository
                    .findByJenjangAndKelasAndStatusAktifTrueOrderByNamaAsc(JENJANG, KELAS);
            Long mtkId = mapelByKode.get("MTK").getId();
            int idx = 0;
            for (Siswa siswa : semuaSiswa7A) {
                int tugas = 78 + (idx * 3) % 18;
                int uts = 74 + (idx * 5) % 21;
                int uas = 76 + (idx * 7) % 20;
                if ("2026007".equals(siswa.getNis())) {
                    tugas = 62; uts = 60; uas = 64;
                }
                seedNilai(siswa.getNis(), mtkId, waliGuru.getId(), tugas, uts, uas, "Nilai semester ganjil");
                idx++;
            }

            if (siswaRepository.existsById("2026001")) {
                seedNilai("2026001", mapelByKode.get("BIN").getId(), guruByKode.get("BIN").getId(), 88, 84, 86, "Aktif berdiskusi");
                seedNilai("2026001", mapelByKode.get("BIG").getId(), guruByKode.get("BIG").getId(), 82, 79, 85, "Perlu latihan speaking");
                seedNilai("2026001", mapelByKode.get("IPA").getId(), guruByKode.get("IPA").getId(), 90, 86, 88, "Praktikum sangat baik");
                seedNilai("2026001", mapelByKode.get("IPS").getId(), guruByKode.get("IPS").getId(), 84, 80, 83, "Cukup baik");
                seedNilai("2026001", mapelByKode.get("PAI").getId(), guruByKode.get("PAI").getId(), 92, 90, 91, "Sangat baik");
            }
        }
    }

    private void ensureSiswaAccount(String nis) {
        if (siswaRepository.existsById(nis) && !userRepository.existsBySiswaNis(nis) && !userRepository.existsByUsername(nis)) {
            userRepository.save(User.builder()
                    .username(nis)
                    .passwordHash(passwordEncoder.encode("siswa123"))
                    .role(Role.SISWA)
                    .siswaNis(nis)
                    .isActive(true)
                    .build());
        }
    }

    private Guru ensureGuru(GuruSeed g) {
        Guru guru = guruRepository.findByNip(g.nip()).orElseGet(() -> guruRepository.save(Guru.builder()
                .nip(g.nip())
                .namaLengkap(g.nama())
                .email(g.email())
                .noHp(g.hp())
                .jenisKelamin(g.jk())
                .bidangStudi(g.bidang())
                .statusAktif(true)
                .build()));

        if (!userRepository.existsByGuruId(guru.getId()) && !userRepository.existsByUsername(g.nip())) {
            userRepository.save(User.builder()
                    .username(g.nip())
                    .passwordHash(passwordEncoder.encode("guru123"))
                    .role(Role.GURU)
                    .guruId(guru.getId())
                    .isActive(true)
                    .build());
        }
        return guru;
    }

    private MataPelajaran ensureMapel(String kode, String nama, int kkm) {
        return mapelRepository.findByKode(kode).orElseGet(() -> mapelRepository.save(MataPelajaran.builder()
                .kode(kode)
                .namaMapel(nama)
                .kkm(kkm)
                .build()));
    }

    private void seedJadwal(MataPelajaran mapel, Guru guru, JadwalPelajaran.Hari hari, String mulai, String selesai) {
        jadwalRepository.save(JadwalPelajaran.builder()
                .mapelId(mapel.getId())
                .guruId(guru.getId())
                .jenjang(JENJANG)
                .kelas(KELAS)
                .hari(hari)
                .jamMulai(LocalTime.parse(mulai))
                .jamSelesai(LocalTime.parse(selesai))
                .ruangan("R. 7A")
                .semester(SEMESTER)
                .build());
    }

    private void seedNilai(String nis, Long mapelId, Long guruId, int tugas, int uts, int uas, String catatan) {
        if (nilaiRepository.findBySiswaNisAndMapelIdAndSemester(nis, mapelId, SEMESTER).isPresent()) {
            return;
        }
        BigDecimal t = BigDecimal.valueOf(tugas);
        BigDecimal u1 = BigDecimal.valueOf(uts);
        BigDecimal u2 = BigDecimal.valueOf(uas);
        BigDecimal akhir = t.multiply(new BigDecimal("0.30"))
                .add(u1.multiply(new BigDecimal("0.30")))
                .add(u2.multiply(new BigDecimal("0.40")))
                .setScale(2, RoundingMode.HALF_UP);
        String predikat = akhir.compareTo(new BigDecimal("90")) >= 0 ? "A"
                : akhir.compareTo(new BigDecimal("80")) >= 0 ? "B"
                : akhir.compareTo(new BigDecimal("70")) >= 0 ? "C" : "D";

        nilaiRepository.save(Nilai.builder()
                .siswaNis(nis)
                .mapelId(mapelId)
                .guruId(guruId)
                .semester(SEMESTER)
                .tugas(t)
                .uts(u1)
                .uas(u2)
                .nilaiAkhir(akhir)
                .predikat(predikat)
                .catatan(catatan)
                .build());
    }
}