// JadwalPelajaranRepository.java
package com.example.demo.repository;

import com.example.demo.model.JadwalPelajaran;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JadwalPelajaranRepository extends JpaRepository<JadwalPelajaran, Long> {
    List<JadwalPelajaran> findByGuruId(Long guruId);
    List<JadwalPelajaran> findByJenjangAndKelas(String jenjang, String kelas);
    boolean existsByGuruIdAndJenjangAndKelas(Long guruId, String jenjang, String kelas);
    boolean existsByGuruIdAndMapelIdAndJenjangAndKelas(Long guruId, Long mapelId, String jenjang, String kelas);
}