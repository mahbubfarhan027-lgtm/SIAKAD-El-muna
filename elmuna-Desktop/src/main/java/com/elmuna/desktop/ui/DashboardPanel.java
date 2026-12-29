package com.elmuna.desktop.ui;

import com.elmuna.desktop.model.DashboardDTO;
import com.elmuna.desktop.model.TransaksiDTO;
import com.elmuna.desktop.service.ApiClientService;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public class DashboardPanel extends JPanel {

    private final ApiClientService api;
    private final JLabel lblSiswaAktif = new JLabel("0 Siswa");
    private final JLabel lblMasukHariIni = new JLabel("Rp 0");
    private final JLabel lblMasukBulanIni = new JLabel("Rp 0");
    private final JLabel lblTunggakan = new JLabel("Rp 0");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public DashboardPanel(ApiClientService api) {
        this.api = api;
        rupiahFormat.setMaximumFractionDigits(0);
        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Dashboard Keuangan & Statistik");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        JButton btnRefresh = new JButton("Refresh Data");
        btnRefresh.addActionListener(e -> loadData());
        header.add(title, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Panel Tengah (Kartu KPI + Tabel Transaksi)
        JPanel centerPanel = new JPanel(new BorderLayout(16, 20));

        // 4 Kartu Ringkasan
        JPanel cardsGrid = new JPanel(new GridLayout(1, 4, 14, 14));
        cardsGrid.add(createStatCard("Siswa Aktif", lblSiswaAktif, "#0f766e"));
        cardsGrid.add(createStatCard("Pemasukan Hari Ini", lblMasukHariIni, "#16A34A"));
        cardsGrid.add(createStatCard("Pemasukan Bulan Ini", lblMasukBulanIni, "#0D9488"));
        cardsGrid.add(createStatCard("Total Tunggakan", lblTunggakan, "#DC2626"));
        centerPanel.add(cardsGrid, BorderLayout.NORTH);

        // Tabel 10 Transaksi Terakhir
        JPanel tableWrapper = new JPanel(new BorderLayout(8, 8));
        JLabel tblTitle = new JLabel("10 Transaksi Pembayaran Terakhir");
        tblTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        tableWrapper.add(tblTitle, BorderLayout.NORTH);

        String[] cols = {"No. Kwitansi", "NIS", "Nama Siswa", "Tagihan", "Nominal Bayar", "Metode", "Kasir", "Waktu"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        // pembuatan kolom Nominal Bayar agar rata kanan, sedangkan kolom NIS, Metode, dan Waktu agar rata tengah
        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(226, 232, 240));
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        // Renderer rata kanan (untuk angka/uang)
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);

        // Renderer rata tengah (untuk kode/status singkat)
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        // Index kolom mulai dari 0:
        // 0=No. Kwitansi, 1=NIS, 2=Nama Siswa, 3=Tagihan,
        // 4=Nominal Bayar, 5=Metode, 6=Kasir, 7=Waktu
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(7).setCellRenderer(centerRenderer);

        tableWrapper.add(new JScrollPane(table), BorderLayout.CENTER);

        centerPanel.add(tableWrapper, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, String accentHex) {
        JPanel card = new JPanel(new BorderLayout(6, 10));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        card.putClientProperty(FlatClientProperties.STYLE,
                "arc: 16; background: darken($Panel.background, 3%); border: 1,1,1,1, $Component.borderColor,,16");

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTitle.setForeground(Color.decode("#64748B"));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        valueLabel.setForeground(Color.decode(accentHex));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }
    

    public void loadData() {
        new SwingWorker<Void, Void>() {
            DashboardDTO stats;
            List<TransaksiDTO> listTrx;
            String errorMsg;

            @Override
            protected Void doInBackground() {
                try {
                    stats = api.getDashboard();
                    listTrx = api.getTransaksiTerbaru();
                } catch (Exception ex) {
                    errorMsg = ex.getMessage();
                }
                return null;
            }

            @Override
            protected void done() {
                if (errorMsg != null) {
                    JOptionPane.showMessageDialog(DashboardPanel.this,
                            "Gagal memuat dashboard: " + errorMsg, "Koneksi Server", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (stats != null) {
                    lblSiswaAktif.setText(stats.totalSiswaAktif + " Siswa");
                    lblMasukHariIni.setText(rupiahFormat.format(stats.pemasukanHariIni));
                    lblMasukBulanIni.setText(rupiahFormat.format(stats.pemasukanBulanIni));
                    lblTunggakan.setText(rupiahFormat.format(stats.totalTunggakan));
                }
                tableModel.setRowCount(0);
                if (listTrx != null) {
                    for (TransaksiDTO t : listTrx) {
                        String nis = (t.tagihanSiswa != null && t.tagihanSiswa.siswa != null) ? t.tagihanSiswa.siswa.nis : "-";
                        String nama = (t.tagihanSiswa != null && t.tagihanSiswa.siswa != null) ? t.tagihanSiswa.siswa.nama : "-";
                        String namaTagihan = (t.tagihanSiswa != null && t.tagihanSiswa.jenisTagihan != null)
                                ? t.tagihanSiswa.jenisTagihan.namaTagihan : "-";
                        String waktu = t.tanggalBayar != null ? t.tanggalBayar.replace("T", " ").substring(0, Math.min(16, t.tanggalBayar.length())) : "-";

                        tableModel.addRow(new Object[]{
                            t.noKwitansi, nis, nama, namaTagihan,
                            rupiahFormat.format(t.nominalBayar), t.metodeBayar, t.namaKasir, waktu
                        });
                    }
                }
                TableUtils.autoFitColumns(table, 24);
            }
        }.execute();
    }
}