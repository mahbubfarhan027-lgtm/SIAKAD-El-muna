// WaliKelasRepository.java
package com.example.demo.repository;

import com.example.demo.model.WaliKelas;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WaliKelasRepository extends JpaRepository<WaliKelas, Long> {
    Optional<WaliKelas> findByGuruId(Long guruId);
    Optional<WaliKelas> findByJenjangAndKelasAndTahunAjaran(String jenjang, String kelas, String tahunAjaran);
    boolean existsByGuruIdAndJenjangAndKelas(Long guruId, String jenjang, String kelas);
}