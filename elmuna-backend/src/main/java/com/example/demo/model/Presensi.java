package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "presensi")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Presensi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "jadwal_id", nullable = false)
    private Long jadwalId;

    @Column(name = "siswa_nis", nullable = false, length = 20)
    private String siswaNis;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "ENUM('HADIR','SAKIT','IZIN','ALPA')")
    private StatusPresensi status;

    @Column(length = 150)
    private String keterangan;

    @Column(name = "dicatat_oleh_guru_id")
    private Long dicatatOlehGuruId;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public enum StatusPresensi {
        HADIR, SAKIT, IZIN, ALPA
    }
}