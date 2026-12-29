package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "surat_peringatan_sk")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SuratPeringatanSk {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nomor_sk", nullable = false, unique = true, length = 50)
    private String nomorSk;

    @Column(name = "siswa_nis", nullable = false, length = 20)
    private String siswaNis;

    @Column(name = "diterbitkan_oleh_guru_id", nullable = false)
    private Long diterbitkanOlehGuruId;

    @Column(nullable = false, length = 20)
    private String jenjang;

    @Column(nullable = false, length = 20)
    private String kelas;

    @Column(name = "jumlah_alpa", nullable = false)
    private Integer jumlahAlpa;

    @Column(name = "jenis_sk", nullable = false, length = 50)
    private String jenisSk;

    @Column(name = "tanggal_terbit", nullable = false)
    private LocalDate tanggalTerbit;

    @Column(columnDefinition = "TEXT")
    private String catatan;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_sk", nullable = false, columnDefinition = "ENUM('TERBIT','DITINDAKLANJUTI','SELESAI')")
    @Builder.Default
    private StatusSk statusSk = StatusSk.TERBIT;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public enum StatusSk {
        TERBIT, DITINDAKLANJUTI, SELESAI
    }
}