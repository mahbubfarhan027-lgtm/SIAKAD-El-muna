package com.elmuna.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DashboardDTO {
    public long totalSiswaAktif;
    public long pemasukanHariIni;
    public long pemasukanBulanIni;
    public long totalTunggakan;

    public DashboardDTO() {}
}