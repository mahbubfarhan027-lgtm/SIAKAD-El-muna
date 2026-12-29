package com.example.demo.repository;

import com.example.demo.model.Siswa;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SiswaRepository extends JpaRepository<Siswa, String> {

    List<Siswa> findByStatusAktifTrue();

    List<Siswa> findByJenjangAndStatusAktifTrue(String jenjang);

    List<Siswa> findByNamaContainingIgnoreCaseOrNisContainingIgnoreCase(String nama, String nis);

    long countByStatusAktifTrue();

    java.util.List<com.example.demo.model.Siswa> findByJenjangAndKelasAndStatusAktifTrueOrderByNamaAsc(String jenjang, String kelas);
}