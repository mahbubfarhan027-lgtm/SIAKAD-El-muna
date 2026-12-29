package com.example.demo.service;

import com.example.demo.model.Siswa;
import com.example.demo.repository.SiswaRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class SiswaService {

    private final SiswaRepository siswaRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final String DEFAULT_PASSWORD_SISWA = "password123"; // Ganti dengan password default yang diinginkan

    public SiswaService(
        SiswaRepository siswaRepository,
        UserRepository userRepository,
        PasswordEncoder passwordEncoder) {
        this.siswaRepository = siswaRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Siswa> getAllSiswaAktif() {
        return siswaRepository.findByStatusAktifTrue();
    }

    public List<Siswa> getSiswaByJenjang(String jenjang) {
        return siswaRepository.findByJenjangAndStatusAktifTrue(jenjang);
    }

    public List<Siswa> cariSiswa(String keyword) {
        return siswaRepository.findByNamaContainingIgnoreCaseOrNisContainingIgnoreCase(keyword, keyword);
    }

    public Siswa getSiswaByNis(String nis) {
        return siswaRepository.findById(nis)
                .orElseThrow(() -> new IllegalArgumentException("Siswa dengan NIS " + nis + " tidak ditemukan."));
    }

    @Transactional
public Siswa tambahSiswa(Siswa siswa) {
    if (siswa.getNis() == null || siswa.getNis().isBlank()) {
        throw new IllegalArgumentException("NIS wajib diisi.");
    }
    if (siswa.getNama() == null || siswa.getNama().isBlank()) {
        throw new IllegalArgumentException("Nama siswa wajib diisi.");
    }

    String nis = siswa.getNis().trim();
    siswa.setNis(nis);

    if (siswaRepository.existsById(nis)) {
        throw new IllegalArgumentException("NIS " + nis + " sudah terdaftar!");
    }
    if (userRepository.existsByUsername(nis)) {
        throw new IllegalArgumentException("Username " + nis + " sudah digunakan oleh akun lain!");
    }

    siswa.setStatusAktif(true);
    Siswa saved = siswaRepository.save(siswa);

    if (!userRepository.existsBySiswaNis(nis)) {
        User user = User.builder()
                .username(nis)
                .passwordHash(passwordEncoder.encode(DEFAULT_PASSWORD_SISWA))
                .role(Role.SISWA)
                .guruId(null)
                .siswaNis(nis)
                .isActive(true)
                .build();
        userRepository.save(user);
    }

    return saved;
}

    @Transactional
public Siswa updateSiswa(String nis, Siswa dataBaru) {
    Siswa siswaLama = getSiswaByNis(nis);
    siswaLama.setNama(dataBaru.getNama());
    siswaLama.setJenjang(dataBaru.getJenjang());
    siswaLama.setKelas(dataBaru.getKelas());
    siswaLama.setJenisKelamin(dataBaru.getJenisKelamin());
    siswaLama.setNamaWali(dataBaru.getNamaWali());
    siswaLama.setNoHpWali(dataBaru.getNoHpWali());
    siswaLama.setStatusAktif(dataBaru.isStatusAktif());
    Siswa saved = siswaRepository.save(siswaLama);

    userRepository.findBySiswaNis(nis).ifPresent(user -> {
        user.setIsActive(saved.isStatusAktif());
        userRepository.save(user);
    });

    return saved;
}

@Transactional
public void nonaktifkanSiswa(String nis) {
    Siswa siswa = getSiswaByNis(nis);
    siswa.setStatusAktif(false);
    siswaRepository.save(siswa);

    userRepository.findBySiswaNis(nis).ifPresent(user -> {
        user.setIsActive(false);
        userRepository.save(user);
    });
}
}