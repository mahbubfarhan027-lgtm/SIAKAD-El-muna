package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "jenis_tagihan")
public class JenisTagihan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String namaTagihan; // Contoh: SPP Juli 2026

    @Column(nullable = false)
    private Long nominal;

    @Column(nullable = false, length = 20)
    private String jenjang;

    @Column(length = 20)
    private String tahunAjaran;

    public JenisTagihan() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNamaTagihan() { return namaTagihan; }
    public void setNamaTagihan(String namaTagihan) { this.namaTagihan = namaTagihan; }
    public Long getNominal() { return nominal; }
    public void setNominal(Long nominal) { this.nominal = nominal; }
    public String getJenjang() { return jenjang; }
    public void setJenjang(String jenjang) { this.jenjang = jenjang; }
    public String getTahunAjaran() { return tahunAjaran; }
    public void setTahunAjaran(String tahunAjaran) { this.tahunAjaran = tahunAjaran; }
}