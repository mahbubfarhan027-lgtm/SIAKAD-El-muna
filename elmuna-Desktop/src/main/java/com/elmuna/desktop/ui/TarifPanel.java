package com.elmuna.desktop.ui;

import com.elmuna.desktop.model.JenisTagihanDTO;
import com.elmuna.desktop.service.ApiClientService;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class TarifPanel extends JPanel {

    private final ApiClientService api;
    private final JTextField txtNamaTagihan = new JTextField();
    private final JTextField txtNominal = new JTextField();
    private final JComboBox<String> cbJenjang = new JComboBox<>(new String[]{"TK", "SD", "SMP", "SMA", "SEMUA"});
    private final JTextField txtTahunAjaran = new JTextField("2026/2027");

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public TarifPanel(ApiClientService api) {
        this.api = api;
        rupiahFormat.setMaximumFractionDigits(0);
        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Master Tarif & Penerbitan Tagihan Massal");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        // Form Tambah Master Tarif
        JPanel formCard = new JPanel(new GridLayout(2, 5, 12, 8));
        formCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        formCard.putClientProperty(FlatClientProperties.STYLE,
                "arc: 16; background: darken($Panel.background, 3%)");

        txtNamaTagihan.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Contoh: SPP Januari 2027");
        txtNominal.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Contoh: 350000");

        formCard.add(new JLabel("Nama Tagihan / Biaya *"));
        formCard.add(new JLabel("Nominal (Rp) *"));
        formCard.add(new JLabel("Target Jenjang *"));
        formCard.add(new JLabel("Tahun Ajaran"));
        formCard.add(new JLabel(""));

        JButton btnTambah = new JButton("Simpan Master Tarif");
        btnTambah.putClientProperty(FlatClientProperties.STYLE, "background: #0f766e; foreground: #FFFFFF; font: bold");

        formCard.add(txtNamaTagihan);
        formCard.add(txtNominal);
        formCard.add(cbJenjang);
        formCard.add(txtTahunAjaran);
        formCard.add(btnTambah);

        // Tabel Daftar Tarif + Tombol Generate Massal
        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.add(formCard, BorderLayout.NORTH);

        String[] cols = {"ID Tarif", "Nama Tagihan", "Nominal", "Target Jenjang", "Tahun Ajaran"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Bar Bawah: Aksi Generate Tagihan Massal
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        JLabel hint = new JLabel("Pilih salah satu tarif pada tabel di atas, lalu klik tombol di samping:");
        JButton btnGenerate = new JButton("Terbitkan Tagihan Massal ke Siswa Aktif");
        btnGenerate.putClientProperty(FlatClientProperties.STYLE,
                "background: #16A34A; foreground: #FFFFFF; font: bold; margin: 8,16,8,16");

        bottomBar.add(hint);
        bottomBar.add(btnGenerate);
        centerPanel.add(bottomBar, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        btnTambah.addActionListener(e -> simpanTarif());
        btnGenerate.addActionListener(e -> generateMassal());
    }

    public void loadData() {
        new SwingWorker<List<JenisTagihanDTO>, Void>() {
            @Override
            protected List<JenisTagihanDTO> doInBackground() throws Exception {
                return api.getAllTarif();
            }

            @Override
            protected void done() {
                try {
                    List<JenisTagihanDTO> list = get();
                    tableModel.setRowCount(0);
                    for (JenisTagihanDTO t : list) {
                        tableModel.addRow(new Object[]{
                            t.id, t.namaTagihan, rupiahFormat.format(t.nominal), t.jenjang, t.tahunAjaran
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TarifPanel.this, "Gagal memuat tarif: " + ex.getMessage());
                }
                TableUtils.autoFitColumns(table, 24);
            }
        }.execute();
    }

    private void simpanTarif() {
        try {
            JenisTagihanDTO dto = new JenisTagihanDTO();
            dto.namaTagihan = txtNamaTagihan.getText().trim();
            dto.nominal = Long.parseLong(txtNominal.getText().trim());
            dto.jenjang = (String) cbJenjang.getSelectedItem();
            dto.tahunAjaran = txtTahunAjaran.getText().trim();

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    api.tambahTarif(dto);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        txtNamaTagihan.setText("");
                        txtNominal.setText("");
                        JOptionPane.showMessageDialog(TarifPanel.this, "Master tarif berhasil disimpan!");
                        loadData();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(TarifPanel.this,
                                ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage(),
                                "Validasi", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nominal harus berupa angka bulat tanpa titik/koma.");
        }
    }

    private void generateMassal() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris tarif terlebih dahulu dari tabel!");
            return;
        }
        Long idTarif = Long.valueOf(tableModel.getValueAt(row, 0).toString());
        String namaTarif = tableModel.getValueAt(row, 1).toString();
        String jenjang = tableModel.getValueAt(row, 3).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Terbitkan tagihan \"" + namaTarif + "\" ke seluruh siswa aktif jenjang " + jenjang + "?\n"
                + "(Siswa yang sudah memiliki tagihan ini otomatis dilewati)",
                "Konfirmasi Terbit Tagihan Massal", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return api.generateTagihanMassal(idTarif);
            }

            @Override
            protected void done() {
                try {
                    String pesan = get();
                    JOptionPane.showMessageDialog(TarifPanel.this, pesan, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TarifPanel.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}