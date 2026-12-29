package com.elmuna.desktop.ui;

import com.elmuna.desktop.model.SiswaDTO;
import com.elmuna.desktop.service.ApiClientService;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class SiswaPanel extends JPanel {

    private final ApiClientService api;
    private final JTextField txtNis = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cbJenjang = new JComboBox<>(new String[]{"TK", "SD", "SMP", "SMA"});
    private final JTextField txtKelas = new JTextField();
    private final JComboBox<String> cbJk = new JComboBox<>(new String[]{"L", "P"});
    private final JTextField txtWali = new JTextField();
    private final JTextField txtHp = new JTextField();

    private final JComboBox<String> cbFilterJenjang = new JComboBox<>(new String[]{"SEMUA", "TK", "SD", "SMP", "SMA"});
    private final JTextField txtCari = new JTextField();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public SiswaPanel(ApiClientService api) {
        this.api = api;
        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Tata Usaha — Manajemen Data Induk Siswa");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        // Panel Form di Kiri
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setPreferredSize(new Dimension(330, 0));
        formCard.setBorder(new EmptyBorder(16, 16, 16, 16));
        formCard.putClientProperty(FlatClientProperties.STYLE,
                "arc: 16; background: darken($Panel.background, 3%)");

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        addFormField(formCard, g, 0, "NIS Siswa *", txtNis);
        addFormField(formCard, g, 1, "Nama Lengkap *", txtNama);
        addFormField(formCard, g, 2, "Jenjang *", cbJenjang);
        addFormField(formCard, g, 3, "Kelas (misal: 7A) *", txtKelas);
        addFormField(formCard, g, 4, "Jenis Kelamin", cbJk);
        addFormField(formCard, g, 5, "Nama Wali Murid", txtWali);
        addFormField(formCard, g, 6, "No. HP Wali", txtHp);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        JButton btnSimpan = new JButton("Tambah Baru");
        btnSimpan.putClientProperty(FlatClientProperties.STYLE, "background: #0f766e; foreground: #FFFFFF; font: bold");
        JButton btnUpdate = new JButton("Update Data");
        JButton btnNonaktif = new JButton("Nonaktifkan");
        btnNonaktif.putClientProperty(FlatClientProperties.STYLE, "foreground: #DC2626");
        JButton btnReset = new JButton("Reset Form");

        btnPanel.add(btnSimpan);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnNonaktif);
        btnPanel.add(btnReset);

        g.gridx = 0;
        g.gridy = 7;
        g.gridwidth = 2;
        g.insets = new Insets(16, 4, 4, 4);
        formCard.add(btnPanel, g);

        g.gridy = 8;
        g.weighty = 1.0;
        formCard.add(new JLabel(), g); // spacer

        add(formCard, BorderLayout.WEST);

        // Panel Tabel di Kanan
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        txtCari.setPreferredSize(new Dimension(220, 30));
        txtCari.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari NIS atau Nama...");
        JButton btnCari = new JButton("Cari / Refresh");

        filterBar.add(new JLabel("Jenjang:"));
        filterBar.add(cbFilterJenjang);
        filterBar.add(txtCari);
        filterBar.add(btnCari);
        rightPanel.add(filterBar, BorderLayout.NORTH);

        String[] cols = {"NIS", "Nama Siswa", "Jenjang", "Kelas", "L/P", "Nama Wali", "No. HP Wali"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        rightPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(rightPanel, BorderLayout.CENTER);

        // Event Listeners
        btnSimpan.addActionListener(e -> simpanSiswa(false));
        btnUpdate.addActionListener(e -> simpanSiswa(true));
        btnNonaktif.addActionListener(e -> nonaktifkanSiswa());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> loadData());
        cbFilterJenjang.addActionListener(e -> loadData());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtNis.setText(tableModel.getValueAt(row, 0).toString());
                txtNis.setEditable(false);
                txtNama.setText(tableModel.getValueAt(row, 1).toString());
                cbJenjang.setSelectedItem(tableModel.getValueAt(row, 2).toString());
                txtKelas.setText(tableModel.getValueAt(row, 3).toString());
                cbJk.setSelectedItem(tableModel.getValueAt(row, 4).toString());
                txtWali.setText(String.valueOf(tableModel.getValueAt(row, 5)));
                txtHp.setText(String.valueOf(tableModel.getValueAt(row, 6)));
            }
        });
    }

    private void addFormField(JPanel panel, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridx = 0;
        g.gridy = row;
        g.gridwidth = 1;
        g.weightx = 0.35;
        panel.add(new JLabel(label), g);

        g.gridx = 1;
        g.weightx = 0.65;
        panel.add(comp, g);
    }

    private void resetForm() {
        txtNis.setText("");
        txtNis.setEditable(true);
        txtNama.setText("");
        cbJenjang.setSelectedIndex(0);
        txtKelas.setText("");
        cbJk.setSelectedIndex(0);
        txtWali.setText("");
        txtHp.setText("");
        table.clearSelection();
    }

    public void loadData() {
        String jenjang = (String) cbFilterJenjang.getSelectedItem();
        String keyword = txtCari.getText().trim();

        new SwingWorker<List<SiswaDTO>, Void>() {
            @Override
            protected List<SiswaDTO> doInBackground() throws Exception {
                return api.getSiswa(jenjang, keyword);
            }

            @Override
            protected void done() {
                try {
                    List<SiswaDTO> list = get();
                    tableModel.setRowCount(0);
                    for (SiswaDTO s : list) {
                        tableModel.addRow(new Object[]{
                            s.nis, s.nama, s.jenjang, s.kelas,
                            s.jenisKelamin != null ? s.jenisKelamin : "-",
                            s.namaWali != null ? s.namaWali : "-",
                            s.noHpWali != null ? s.noHpWali : "-"
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(SiswaPanel.this, "Gagal memuat siswa: " + ex.getMessage());
                }
                TableUtils.autoFitColumns(table, 24);
            }
        }.execute();
    }

    private void simpanSiswa(boolean isUpdate) {
        SiswaDTO dto = new SiswaDTO();
        dto.nis = txtNis.getText().trim();
        dto.nama = txtNama.getText().trim();
        dto.jenjang = (String) cbJenjang.getSelectedItem();
        dto.kelas = txtKelas.getText().trim();
        dto.jenisKelamin = (String) cbJk.getSelectedItem();
        dto.namaWali = txtWali.getText().trim();
        dto.noHpWali = txtHp.getText().trim();
        dto.statusAktif = true;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (isUpdate) {
                    api.updateSiswa(dto.nis, dto);
                } else {
                    api.tambahSiswa(dto);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(SiswaPanel.this,
                            isUpdate ? "Data siswa berhasil diperbarui!" : "Siswa baru berhasil ditambahkan!");
                    resetForm();
                    loadData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(SiswaPanel.this,
                            ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage(),
                            "Validasi Data", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void nonaktifkanSiswa() {
        String nis = txtNis.getText().trim();
        if (nis.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih siswa dari tabel terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Nonaktifkan siswa dengan NIS " + nis + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                api.nonaktifkanSiswa(nis);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(SiswaPanel.this, "Siswa berhasil dinonaktifkan.");
                    resetForm();
                    loadData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(SiswaPanel.this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}