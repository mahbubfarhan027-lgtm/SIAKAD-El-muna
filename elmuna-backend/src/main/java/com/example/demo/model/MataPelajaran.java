package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "mata_pelajaran")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MataPelajaran {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String kode;

    @Column(name = "nama_mapel", nullable = false, length = 100)
    private String namaMapel;

    @Column(nullable = false)
    @Builder.Default
    private Integer kkm = 75;
}