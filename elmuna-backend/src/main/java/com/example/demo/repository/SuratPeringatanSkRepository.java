// SuratPeringatanSkRepository.java
package com.example.demo.repository;

import com.example.demo.model.SuratPeringatanSk;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SuratPeringatanSkRepository extends JpaRepository<SuratPeringatanSk, Long> {
    List<SuratPeringatanSk> findByJenjangAndKelasOrderByTanggalTerbitDescIdDesc(String jenjang, String kelas);
    List<SuratPeringatanSk> findBySiswaNisOrderByTanggalTerbitDescIdDesc(String siswaNis);
    boolean existsByNomorSk(String nomorSk);
}