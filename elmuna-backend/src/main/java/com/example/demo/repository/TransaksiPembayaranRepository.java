package com.example.demo.repository;

import com.example.demo.model.TransaksiPembayaran;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TransaksiPembayaranRepository extends JpaRepository<TransaksiPembayaran, String> {

    List<TransaksiPembayaran> findByTanggalBayarBetweenOrderByTanggalBayarDesc(
            LocalDateTime start, LocalDateTime end);

    List<TransaksiPembayaran> findTop10ByOrderByTanggalBayarDesc();
    
    List<TransaksiPembayaran> findByTagihanSiswa_Siswa_NisOrderByTanggalBayarDesc(String nis);

    // Menghitung urutan kuitansi pada tanggal tertentu (misal prefix "KWT-20261215-")
    long countByNoKwitansiStartingWith(String prefix);

    // Menghitung total pemasukan pada rentang waktu tertentu (hari ini / bulan ini)
    @Query("SELECT COALESCE(SUM(t.nominalBayar), 0) FROM TransaksiPembayaran t " +
           "WHERE t.tanggalBayar BETWEEN :start AND :end")
    Long sumPemasukanBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}