package com.elmuna.desktop.ui;

import com.elmuna.desktop.model.SiswaDTO;
import com.elmuna.desktop.model.TagihanSiswaDTO;
import com.elmuna.desktop.model.TransaksiDTO;
import com.elmuna.desktop.service.ApiClientService;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;


public class KasirPanel extends JPanel {

    private final ApiClientService api;
    private final JTextField txtNis = new JTextField();
    private final JLabel lblInfoSiswa = new JLabel("Masukkan NIS siswa lalu tekan Cek Tagihan");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<TagihanSiswaDTO> daftarTagihanAktif = new ArrayList<>();

    private final JTextField txtNominalBayar = new JTextField();
    private final JComboBox<String> cbMetode = new JComboBox<>(new String[]{"TUNAI", "TRANSFER"});
    private final JTextField txtKasir = new JTextField("Admin TU");
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public KasirPanel(ApiClientService api) {
        this.api = api;
        rupiahFormat.setMaximumFractionDigits(0);
        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header + Pencarian NIS Siswa
        JPanel topSection = new JPanel(new BorderLayout(12, 12));
        JLabel title = new JLabel("Loket Kasir — Pembayaran Tagihan & SPP");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        topSection.add(title, BorderLayout.NORTH);

        JPanel searchCard = new JPanel(new BorderLayout(12, 8));
        searchCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        searchCard.putClientProperty(FlatClientProperties.STYLE,
                "arc: 16; background: darken($Panel.background, 3%)");

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        inputRow.setOpaque(false);
        txtNis.setPreferredSize(new Dimension(200, 32));
        txtNis.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ketik NIS (misal: 2026001)");
        JButton btnCek = new JButton("Cek Tagihan Siswa");
        btnCek.putClientProperty(FlatClientProperties.STYLE, "background: #0f766e; foreground: #FFFFFF; font: bold");

        inputRow.add(new JLabel("NIS Siswa:"));
        inputRow.add(txtNis);
        inputRow.add(btnCek);

        lblInfoSiswa.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblInfoSiswa.setForeground(Color.decode("#0f766e"));

        searchCard.add(inputRow, BorderLayout.WEST);
        searchCard.add(lblInfoSiswa, BorderLayout.EAST);
        topSection.add(searchCard, BorderLayout.CENTER);
        add(topSection, BorderLayout.NORTH);

        // Tabel Tagihan Belum Lunas
        String[] cols = {"ID Tagihan", "Nama Tagihan", "Total Tagihan", "Sisa Tagihan", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Panel Proses Pembayaran di Bawah
        JPanel payCard = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        payCard.setBorder(new EmptyBorder(12, 16, 12, 16));
        payCard.putClientProperty(FlatClientProperties.STYLE,
                "arc: 16; background: darken($Panel.background, 3%)");

        txtNominalBayar.setPreferredSize(new Dimension(160, 32));
        txtKasir.setPreferredSize(new Dimension(130, 32));
        JButton btnBayar = new JButton("Proses Bayar & Kuitansi");
        btnBayar.putClientProperty(FlatClientProperties.STYLE,
                "background: #16A34A; foreground: #FFFFFF; font: bold; margin: 8,18,8,18");

        payCard.add(new JLabel("Nominal Bayar (Rp):"));
        payCard.add(txtNominalBayar);
        payCard.add(new JLabel("Metode:"));
        payCard.add(cbMetode);
        payCard.add(new JLabel("Kasir:"));
        payCard.add(txtKasir);
        payCard.add(btnBayar);
        add(payCard, BorderLayout.SOUTH);

        // Events
        btnCek.addActionListener(e -> cariTagihanSiswa());
        txtNis.addActionListener(e -> cariTagihanSiswa());
        btnBayar.addActionListener(e -> prosesBayar());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0 && row < daftarTagihanAktif.size()) {
                txtNominalBayar.setText(String.valueOf(daftarTagihanAktif.get(row).sisaTagihan));
            }
        });
    }

    private void cariTagihanSiswa() {
        String nis = txtNis.getText().trim();
        if (nis.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan NIS siswa terlebih dahulu.");
            return;
        }

        new SwingWorker<Void, Void>() {
            List<TagihanSiswaDTO> tagihanList;
            List<SiswaDTO> siswaList;
            String err;

            @Override
            protected Void doInBackground() {
                try {
                    siswaList = api.getSiswa(null, nis);
                    tagihanList = api.getTagihanBelumLunas(nis);
                } catch (Exception ex) {
                    err = ex.getMessage();
                }
                return null;
            }

            @Override
            protected void done() {
                if (err != null) {
                    JOptionPane.showMessageDialog(KasirPanel.this, "Gagal mencari data: " + err);
                    return;
                }
                if (siswaList != null && !siswaList.isEmpty()) {
                    SiswaDTO s = siswaList.get(0);
                    lblInfoSiswa.setText(s.nama + "  |  " + s.jenjang + " - Kelas " + s.kelas);
                } else {
                    lblInfoSiswa.setText("Siswa tidak ditemukan");
                }

                daftarTagihanAktif = tagihanList != null ? tagihanList : new ArrayList<>();
                tableModel.setRowCount(0);
                txtNominalBayar.setText("");

                for (TagihanSiswaDTO t : daftarTagihanAktif) {
                    tableModel.addRow(new Object[]{
                        t.id,
                        t.jenisTagihan != null ? t.jenisTagihan.namaTagihan : "-",
                        rupiahFormat.format(t.totalTagihan),
                        rupiahFormat.format(t.sisaTagihan),
                        t.statusBayar
                    });
                }
                if (daftarTagihanAktif.isEmpty()) {
                    JOptionPane.showMessageDialog(KasirPanel.this, "Tidak ada tunggakan tagihan untuk NIS " + nis + ".");
                }
                TableUtils.autoFitColumns(table, 24);
            }
        }.execute();
    }

    private void prosesBayar() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu tagihan pada tabel terlebih dahulu!");
            return;
        }

        try {
            Long tagihanId = daftarTagihanAktif.get(row).id;
            Long nominal = Long.parseLong(txtNominalBayar.getText().trim());
            String metode = (String) cbMetode.getSelectedItem();
            String kasir = txtKasir.getText().trim();

            new SwingWorker<TransaksiDTO, Void>() {
                @Override
                protected TransaksiDTO doInBackground() throws Exception {
                    return api.prosesPembayaran(tagihanId, nominal, metode, kasir);
                }

                @Override
                protected void done() {
                    try {
                        TransaksiDTO trx = get();
                        tampilkanDialogKuitansi(trx);
                        cariTagihanSiswa(); // Refresh sisa tagihan
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(KasirPanel.this,
                                ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage(),
                                "Pembayaran Ditolak", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nominal bayar harus berupa angka bulat.");
        }
    }

    private void tampilkanDialogKuitansi(TransaksiDTO trx) {
        String noKwitansi = trx.noKwitansi != null ? trx.noKwitansi : "-";
        String tanggal = (trx.tanggalBayar != null && !trx.tanggalBayar.isBlank())
                ? trx.tanggalBayar.replace("T", " ").substring(0, Math.min(19, trx.tanggalBayar.length()))
                : "-";
        String kasir = trx.namaKasir != null ? trx.namaKasir : "-";
        String metode = trx.metodeBayar != null ? trx.metodeBayar : "-";

        String nis = (trx.tagihanSiswa != null && trx.tagihanSiswa.siswa != null && trx.tagihanSiswa.siswa.nis != null)
                ? trx.tagihanSiswa.siswa.nis : "-";
        String nama = (trx.tagihanSiswa != null && trx.tagihanSiswa.siswa != null && trx.tagihanSiswa.siswa.nama != null)
                ? trx.tagihanSiswa.siswa.nama : "-";
        String kelas = (trx.tagihanSiswa != null && trx.tagihanSiswa.siswa != null)
                ? trx.tagihanSiswa.siswa.jenjang + " - " + trx.tagihanSiswa.siswa.kelas : "-";
        String item = (trx.tagihanSiswa != null && trx.tagihanSiswa.jenisTagihan != null && trx.tagihanSiswa.jenisTagihan.namaTagihan != null)
                ? trx.tagihanSiswa.jenisTagihan.namaTagihan : "-";
        String status = (trx.tagihanSiswa != null && trx.tagihanSiswa.statusBayar != null)
                ? trx.tagihanSiswa.statusBayar : "-";
        String sisa = trx.tagihanSiswa != null ? rupiahFormat.format(trx.tagihanSiswa.sisaTagihan) : rupiahFormat.format(0);
        String bayar = rupiahFormat.format(trx.nominalBayar);

        String struk = """
                ================================================
                          YAYASAN PENDIDIKAN EL-MUNA
                     BUKTI PEMBAYARAN RESMI (KUITANSI)
                ================================================
                No. Kuitansi : %s
                Tanggal      : %s
                Kasir        : %s (%s)
                ------------------------------------------------
                NIS          : %s
                Nama Siswa   : %s
                Jenjang/Kls  : %s
                ------------------------------------------------
                Pembayaran   : %s
                Nominal Bayar: %s
                Status       : %s
                Sisa Tagihan : %s
                ================================================
                 Terima kasih. Simpan bukti pembayaran ini.
                ================================================
                """.formatted(
                noKwitansi, tanggal, kasir, metode,
                nis, nama, kelas, item, bayar, status, sisa
        );

        JTextArea area = new JTextArea(struk);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setEditable(false);
        area.setBorder(new EmptyBorder(12, 14, 12, 14));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(480, 320));

        // 1. Cetak langsung ke printer fisik / CUPS
        JButton btnPrint = new JButton("Cetak Printer");
        btnPrint.addActionListener(e -> {
            PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
            if (services == null || services.length == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Belum ada printer yang terdeteksi di sistem.\n"
                        + "Gunakan tombol \"Simpan / Cetak PDF\" (lewat browser),\n"
                        + "atau install printer virtual PDF di Ubuntu (printer-driver-cups-pdf).",
                        "Printer Tidak Ditemukan",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }
            try {
                area.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak: " + ex.getMessage(),
                        "Error Cetak", JOptionPane.ERROR_MESSAGE);
            }
        });

        // 2. Buka kuitansi rapi di browser untuk Save as PDF / Print
        JButton btnPdf = new JButton("Simpan / Cetak PDF");
        btnPdf.putClientProperty(FlatClientProperties.STYLE,
                "background: #0f766e; foreground: #FFFFFF; font: bold");
        btnPdf.addActionListener(e -> bukaKuitansiDiBrowser(
                noKwitansi, tanggal, kasir, metode,
                nis, nama, kelas, item, bayar, status, sisa
        ));
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        btnPanel.add(btnPdf);
        btnPanel.add(btnPrint);

        JPanel panel = new JPanel(new BorderLayout(8, 10));
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, panel,
                "Kuitansi Pembayaran — " + noKwitansi, JOptionPane.PLAIN_MESSAGE);
    }

    private void bukaKuitansiDiBrowser(
            String noKwitansi, String tanggal, String kasir, String metode,
            String nis, String nama, String kelas, String item,
            String bayar, String status, String sisa) {
        String html = """
                <!doctype html>
                <html lang="id">
                <head>
                  <meta charset="UTF-8">
                  <title>Kuitansi %s</title>
                  <style>
                    body { font-family: "Times New Roman", serif; background: #e5ebe9; margin: 0; padding: 24px; color: #0f172a; }
                    .toolbar { max-width: 720px; margin: 0 auto 16px; display: flex; justify-content: flex-end; font-family: system-ui, sans-serif; }
                    .toolbar button { padding: 9px 18px; border: none; border-radius: 8px; background: #0f766e; color: #fff; font-weight: 600; cursor: pointer; }
                    .paper { max-width: 720px; margin: 0 auto; background: #fff; padding: 36px 44px; box-shadow: 0 6px 20px rgba(0,0,0,0.1); }
                    .kop { text-align: center; border-bottom: 3px double #0f172a; padding-bottom: 12px; margin-bottom: 20px; }
                    .kop h1 { margin: 0; font-size: 20px; letter-spacing: 0.04em; }
                    .kop p { margin: 4px 0 0; font-size: 13px; color: #334155; }
                    .judul { text-align: center; margin-bottom: 20px; }
                    .judul h2 { margin: 0; font-size: 17px; text-decoration: underline; }
                    table.meta { width: 100%%; border-collapse: collapse; margin-bottom: 18px; font-size: 15px; }
                    table.meta td { padding: 4px 6px; vertical-align: top; }
                    table.detail { width: 100%%; border-collapse: collapse; margin-bottom: 24px; font-size: 15px; }
                    table.detail th, table.detail td { border: 1px solid #0f172a; padding: 10px 12px; }
                    table.detail th { background: #f1f5f9; text-align: left; }
                    .right { text-align: right; }
                    .ttd-wrap { display: flex; justify-content: flex-end; margin-top: 40px; }
                    .ttd { width: 240px; text-align: center; font-size: 14px; }
                    .ttd-space { height: 64px; }
                    @media print {
                      body { background: #fff; padding: 0; }
                      .toolbar { display: none; }
                      .paper { box-shadow: none; padding: 10mm 12mm; }
                    }
                  </style>
                </head>
                <body>
                  <div class="toolbar">
                    <button onclick="window.print()">Cetak / Simpan PDF</button>
                  </div>
                  <div class="paper">
                    <div class="kop">
                      <h1>YAYASAN PENDIDIKAN EL-MUNA</h1>
                      <p>Bukti Pembayaran Resmi — Tata Usaha & Kasir</p>
                    </div>
                    <div class="judul">
                      <h2>KUITANSI PEMBAYARAN</h2>
                      <div>Nomor: %s</div>
                    </div>
                    <table class="meta">
                      <tr><td style="width:170px">Telah Terima Dari</td><td style="width:12px">:</td><td>%s (NIS: %s)</td></tr>
                      <tr><td>Kelas / Jenjang</td><td>:</td><td>%s</td></tr>
                      <tr><td>Tanggal Bayar</td><td>:</td><td>%s</td></tr>
                      <tr><td>Metode Pembayaran</td><td>:</td><td>%s</td></tr>
                      <tr><td>Status Tagihan</td><td>:</td><td><strong>%s</strong> (Sisa: %s)</td></tr>
                    </table>
                    <table class="detail">
                      <thead>
                        <tr><th>Uraian Pembayaran</th><th class="right">Nominal</th></tr>
                      </thead>
                      <tbody>
                        <tr><td>%s</td><td class="right">%s</td></tr>
                        <tr><td class="right"><strong>TOTAL DIBAYAR</strong></td><td class="right"><strong>%s</strong></td></tr>
                      </tbody>
                    </table>
                    <div class="ttd-wrap">
                      <div class="ttd">
                        <div>Petugas Kasir TU,</div>
                        <div class="ttd-space"></div>
                        <div><strong><u>%s</u></strong></div>
                      </div>
                    </div>
                  </div>
                </body>
                </html>
                """.formatted(
                escapeHtml(noKwitansi), escapeHtml(noKwitansi),
                escapeHtml(nama), escapeHtml(nis),
                escapeHtml(kelas), escapeHtml(tanggal),
                escapeHtml(metode), escapeHtml(status), escapeHtml(sisa),
                escapeHtml(item), escapeHtml(bayar), escapeHtml(bayar),
                escapeHtml(kasir)
        );

        try {
            String safeFile = noKwitansi.replaceAll("[^a-zA-Z0-9_-]", "_");
            Path tempFile = Files.createTempFile("kuitansi-" + safeFile + "-", ".html");
            Files.writeString(tempFile, html, StandardCharsets.UTF_8);

            boolean opened = false;
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                try {
                    Desktop.getDesktop().browse(tempFile.toUri());
                    opened = true;
                } catch (Exception ignored) {
                    // fallback ke xdg-open di Linux
                }
            }
            if (!opened) {
                new ProcessBuilder("xdg-open", tempFile.toAbsolutePath().toString()).start();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka kuitansi PDF: " + ex.getMessage(),
                    "Gagal Membuka Browser", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String escapeHtml(String text) {
        if (text == null) return "-";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
}