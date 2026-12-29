package com.elmuna.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TagihanSiswaDTO {
    public Long id;
    public SiswaDTO siswa;
    public JenisTagihanDTO jenisTagihan;
    public Long totalTagihan;
    public Long sisaTagihan;
    public String statusBayar;

    public TagihanSiswaDTO() {}
}