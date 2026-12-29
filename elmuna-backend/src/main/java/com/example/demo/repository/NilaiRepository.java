// NilaiRepository.java
package com.example.demo.repository;

import com.example.demo.model.Nilai;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NilaiRepository extends JpaRepository<Nilai, Long> {
    Optional<Nilai> findBySiswaNisAndMapelIdAndSemester(String siswaNis, Long mapelId, String semester);
    List<Nilai> findByMapelIdAndSemesterAndSiswaNisIn(Long mapelId, String semester, Collection<String> siswaNisList);
    List<Nilai> findBySiswaNisOrderBySemesterDescMapelIdAsc(String siswaNis);
}