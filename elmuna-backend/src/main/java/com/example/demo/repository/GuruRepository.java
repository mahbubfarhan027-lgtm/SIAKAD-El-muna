package com.example.demo.repository;

import com.example.demo.model.Guru;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuruRepository extends JpaRepository<Guru, Long> {
    boolean existsByNip(String nip);
    boolean existsByEmail(String email);
    List<Guru> findByStatusAktifTrue();
    List<Guru> findByNamaLengkapContainingIgnoreCaseOrNipContainingIgnoreCase(String nama, String nip);
    Optional<Guru> findByNip(String nip);
}