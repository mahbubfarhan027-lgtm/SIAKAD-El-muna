package com.elmuna.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransaksiDTO {
    public String noKwitansi;
    public TagihanSiswaDTO tagihanSiswa;
    public Long nominalBayar;
    public String tanggalBayar;
    public String metodeBayar;
    public String namaKasir;

    public TransaksiDTO() {}
}