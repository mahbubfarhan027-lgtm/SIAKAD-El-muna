// MataPelajaranRepository.java
package com.example.demo.repository;

import com.example.demo.model.MataPelajaran;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MataPelajaranRepository extends JpaRepository<MataPelajaran, Long> {
    Optional<MataPelajaran> findByKode(String kode);
}