package com.example.demo.repository;

import com.example.demo.model.JenisTagihan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JenisTagihanRepository extends JpaRepository<JenisTagihan, Long> {

    List<JenisTagihan> findByJenjang(String jenjang);
}