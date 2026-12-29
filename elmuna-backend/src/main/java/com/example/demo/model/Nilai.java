package com.example.demo.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "nilai")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Nilai {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "siswa_nis", nullable = false, length = 20)
    private String siswaNis;

    @Column(name = "mapel_id", nullable = false)
    private Long mapelId;

    @Column(name = "guru_id", nullable = false)
    private Long guruId;

    @Column(nullable = false, length = 20)
    private String semester;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal tugas;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal uts;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal uas;

    @Column(name = "nilai_akhir", nullable = false, precision = 5, scale = 2)
    private BigDecimal nilaiAkhir;

    @Column(nullable = false, length = 2)
    private String predikat;

    @Column(length = 150)
    private String catatan;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = LocalDateTime.now();
    }
}