package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalTime;
import lombok.*;

@Entity
@Table(name = "jadwal_pelajaran")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class JadwalPelajaran {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "mapel_id", nullable = false)
    private Long mapelId;

    @Column(name = "guru_id", nullable = false)
    private Long guruId;

    @Column(nullable = false, length = 20)
    private String jenjang;

    @Column(nullable = false, length = 20)
    private String kelas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "ENUM('SENIN','SELASA','RABU','KAMIS','JUMAT','SABTU')")
    private Hari hari;

    @Column(name = "jam_mulai", nullable = false)
    private LocalTime jamMulai;

    @Column(name = "jam_selesai", nullable = false)
    private LocalTime jamSelesai;

    @Column(length = 30)
    private String ruangan;

    @Column(nullable = false, length = 20)
    private String semester;

    public enum Hari {
        SENIN, SELASA, RABU, KAMIS, JUMAT, SABTU
    }
}