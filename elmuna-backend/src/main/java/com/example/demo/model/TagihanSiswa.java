package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tagihan_siswa")
public class TagihanSiswa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "nis", nullable = false)
    private Siswa siswa;

    @ManyToOne
    @JoinColumn(name = "jenis_tagihan_id", nullable = false)
    private JenisTagihan jenisTagihan;

    @Column(nullable = false)
    private Long totalTagihan;

    @Column(nullable = false)
    private Long sisaTagihan;

    @Column(nullable = false, length = 20)
    private String statusBayar = "BELUM_LUNAS"; // BELUM_LUNAS, CICIL, LUNAS

    public TagihanSiswa() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Siswa getSiswa() { return siswa; }
    public void setSiswa(Siswa siswa) { this.siswa = siswa; }
    public JenisTagihan getJenisTagihan() { return jenisTagihan; }
    public void setJenisTagihan(JenisTagihan jenisTagihan) { this.jenisTagihan = jenisTagihan; }
    public Long getTotalTagihan() { return totalTagihan; }
    public void setTotalTagihan(Long totalTagihan) { this.totalTagihan = totalTagihan; }
    public Long getSisaTagihan() { return sisaTagihan; }
    public void setSisaTagihan(Long sisaTagihan) { this.sisaTagihan = sisaTagihan; }
    public String getStatusBayar() { return statusBayar; }
    public void setStatusBayar(String statusBayar) { this.statusBayar = statusBayar; }
}