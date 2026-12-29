package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "guru")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Guru {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 30, unique = true)
    private String nip;

    @Column(name = "nama_lengkap", nullable = false, length = 100)
    private String namaLengkap;

    @Column(length = 100, unique = true)
    private String email;

    @Column(name = "no_hp", length = 20)
    private String noHp;

    @Enumerated(EnumType.STRING)
    @Column(name = "jenis_kelamin", nullable = false, columnDefinition = "ENUM('L','P')")
    private JenisKelamin jenisKelamin;

    @Column(name = "bidang_studi", length = 100)
    private String bidangStudi;

    @Column(name = "status_aktif", nullable = false)
    @Builder.Default
    private Boolean statusAktif = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum JenisKelamin {
        L, P
    }
}