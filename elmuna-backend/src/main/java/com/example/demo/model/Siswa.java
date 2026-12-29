package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "siswa")
public class Siswa {
    @Id
    @Column(length = 20)
    private String nis;

    @Column(nullable = false, length = 100)
    private String nama;

    @Column(nullable = false, length = 20)
    private String jenjang; // TK, SD, SMP, SMA

    @Column(nullable = false, length = 20)
    private String kelas;

    @Column(length = 10)
    private String jenisKelamin;

    @Column(length = 100)
    private String namaWali;

    @Column(length = 20)
    private String noHpWali;

    private boolean statusAktif = true;

    // Buat Constructor kosong, Getter, dan Setter (Alt + Insert di NetBeans)
    public Siswa() {}

    public String getNis() { return nis; }
    public void setNis(String nis) { this.nis = nis; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getJenjang() { return jenjang; }
    public void setJenjang(String jenjang) { this.jenjang = jenjang; }
    public String getKelas() { return kelas; }
    public void setKelas(String kelas) { this.kelas = kelas; }
    public String getJenisKelamin() { return jenisKelamin; }
    public void setJenisKelamin(String jenisKelamin) { this.jenisKelamin = jenisKelamin; }
    public String getNamaWali() { return namaWali; }
    public void setNamaWali(String namaWali) { this.namaWali = namaWali; }
    public String getNoHpWali() { return noHpWali; }
    public void setNoHpWali(String noHpWali) { this.noHpWali = noHpWali; }
    public boolean isStatusAktif() { return statusAktif; }
    public void setStatusAktif(boolean statusAktif) { this.statusAktif = statusAktif; }
}