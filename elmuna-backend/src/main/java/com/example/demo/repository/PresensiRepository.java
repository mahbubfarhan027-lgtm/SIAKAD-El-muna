// PresensiRepository.java
package com.example.demo.repository;

import com.example.demo.model.Presensi;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PresensiRepository extends JpaRepository<Presensi, Long> {
    List<Presensi> findByJadwalIdAndTanggal(Long jadwalId, LocalDate tanggal);
    Optional<Presensi> findByJadwalIdAndSiswaNisAndTanggal(Long jadwalId, String siswaNis, LocalDate tanggal);
    List<Presensi> findBySiswaNisOrderByTanggalDesc(String siswaNis);
    List<Presensi> findBySiswaNisIn(Collection<String> siswaNisList);
    long countBySiswaNisAndStatus(String siswaNis, Presensi.StatusPresensi status);
}