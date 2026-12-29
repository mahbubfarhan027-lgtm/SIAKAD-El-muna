package com.elmuna.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SiswaDTO {
    public String nis;
    public String nama;
    public String jenjang;
    public String kelas;
    public String jenisKelamin;
    public String namaWali;
    public String noHpWali;
    public boolean statusAktif = true;

    public SiswaDTO() {}
}