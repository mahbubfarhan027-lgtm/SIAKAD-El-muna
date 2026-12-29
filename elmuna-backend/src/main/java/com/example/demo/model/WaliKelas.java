package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "wali_kelas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WaliKelas {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "guru_id", nullable = false, unique = true)
    private Long guruId;

    @Column(nullable = false, length = 20)
    private String jenjang;

    @Column(nullable = false, length = 20)
    private String kelas;

    @Column(name = "tahun_ajaran", nullable = false, length = 20)
    private String tahunAjaran;
}