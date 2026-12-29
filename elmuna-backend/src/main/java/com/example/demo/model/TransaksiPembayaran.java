package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaksi_pembayaran")
public class TransaksiPembayaran {
    @Id
    @Column(length = 30)
    private String noKwitansi; // Contoh: KWT-20261215-001

    @ManyToOne
    @JoinColumn(name = "tagihan_id", nullable = false)
    private TagihanSiswa tagihanSiswa;

    @Column(nullable = false)
    private Long nominalBayar;

    @Column(nullable = false)
    private LocalDateTime tanggalBayar;

    @Column(nullable = false, length = 20)
    private String metodeBayar; // TUNAI, TRANSFER

    @Column(nullable = false, length = 60)
    private String namaKasir;

    public TransaksiPembayaran() {}

    public String getNoKwitansi() { return noKwitansi; }
    public void setNoKwitansi(String noKwitansi) { this.noKwitansi = noKwitansi; }
    public TagihanSiswa getTagihanSiswa() { return tagihanSiswa; }
    public void setTagihanSiswa(TagihanSiswa tagihanSiswa) { this.tagihanSiswa = tagihanSiswa; }
    public Long getNominalBayar() { return nominalBayar; }
    public void setNominalBayar(Long nominalBayar) { this.nominalBayar = nominalBayar; }
    public LocalDateTime getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(LocalDateTime tanggalBayar) { this.tanggalBayar = tanggalBayar; }
    public String getMetodeBayar() { return metodeBayar; }
    public void setMetodeBayar(String metodeBayar) { this.metodeBayar = metodeBayar; }
    public String getNamaKasir() { return namaKasir; }
    public void setNamaKasir(String namaKasir) { this.namaKasir = namaKasir; }
}