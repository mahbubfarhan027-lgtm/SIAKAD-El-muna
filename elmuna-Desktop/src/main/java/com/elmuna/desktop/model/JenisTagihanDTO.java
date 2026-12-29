package com.elmuna.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class JenisTagihanDTO {
    public Long id;
    public String namaTagihan;
    public Long nominal;
    public String jenjang;
    public String tahunAjaran;

    public JenisTagihanDTO() {}

    @Override
    public String toString() {
        return namaTagihan + " (" + jenjang + " - Rp " + String.format("%,d", nominal) + ")";
    }
}