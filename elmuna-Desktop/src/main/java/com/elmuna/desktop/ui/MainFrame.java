package com.elmuna.desktop.ui;

import com.elmuna.desktop.service.ApiClientService;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final DashboardPanel dashboardPanel;
    private final SiswaPanel siswaPanel;
    private final TarifPanel tarifPanel;
    private final KasirPanel kasirPanel;
    private boolean isDark = false;

    public MainFrame() {
        setTitle("SIAKAD El-muna — Aplikasi Tata Usaha & Kasir");
        setSize(1200, 740);
        setMinimumSize(new Dimension(1024, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        ApiClientService api = new ApiClientService();
        dashboardPanel = new DashboardPanel(api);
        siswaPanel = new SiswaPanel(api);
        tarifPanel = new TarifPanel(api);
        kasirPanel = new KasirPanel(api);

        // Sidebar Kiri
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));
        sidebar.putClientProperty(FlatClientProperties.STYLE,
                "background: darken($Panel.background, 5%); border: 0,0,0,1, $Component.borderColor");

        // Logo / Brand Yayasan
        JPanel brandBox = new JPanel(new GridLayout(2, 1, 0, 4));
        brandBox.setOpaque(false);
        brandBox.setBorder(new EmptyBorder(0, 8, 24, 8));
        JLabel lblBrand = new JLabel("EL-MUNA");
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblBrand.setForeground(Color.decode("#0f766e"));
        JLabel lblSub = new JLabel("SIAKAD & Kasir Yayasan");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        brandBox.add(lblBrand);
        brandBox.add(lblSub);
        sidebar.add(brandBox, BorderLayout.NORTH);

        // Tombol Menu Navigasi
        JPanel menuBox = new JPanel(new GridLayout(4, 1, 0, 8));
        menuBox.setOpaque(false);
        JButton btnDash = createNavButton("Dashboard Keuangan");
        JButton btnSiswa = createNavButton("Data Siswa (TU)");
        JButton btnTarif = createNavButton("Tarif & Tagihan");
        JButton btnKasir = createNavButton("Loket Kasir");

        menuBox.add(btnDash);
        menuBox.add(btnSiswa);
        menuBox.add(btnTarif);
        menuBox.add(btnKasir);

        // Bungkus dengan BorderLayout.NORTH agar tombol tidak melar ke bawah
        JPanel menuWrap = new JPanel(new BorderLayout());
        menuWrap.setOpaque(false);
        menuWrap.add(menuBox, BorderLayout.NORTH);
        sidebar.add(menuWrap, BorderLayout.CENTER);

        // Tombol Switch Tema Light/Dark di Bawah Sidebar
        JButton btnTheme = new JButton("Mode Gelap (Dark)");
        btnTheme.addActionListener(e -> {
            isDark = !isDark;
            if (isDark) {
                FlatDarkLaf.setup();
                btnTheme.setText("Mode Terang (Light)");
            } else {
                FlatLightLaf.setup();
                btnTheme.setText("Mode Gelap (Dark)");
            }
            FlatLaf.updateUI();
        });
        sidebar.add(btnTheme, BorderLayout.SOUTH);

        // Daftarkan Halaman ke CardLayout
        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(siswaPanel, "SISWA");
        contentPanel.add(tarifPanel, "TARIF");
        contentPanel.add(kasirPanel, "KASIR");

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Navigasi & Auto-Refresh
        btnDash.addActionListener(e -> {
            cardLayout.show(contentPanel, "DASHBOARD");
            dashboardPanel.loadData();
        });
        btnSiswa.addActionListener(e -> {
            cardLayout.show(contentPanel, "SISWA");
            siswaPanel.loadData();
        });
        btnTarif.addActionListener(e -> {
            cardLayout.show(contentPanel, "TARIF");
            tarifPanel.loadData();
        });
        btnKasir.addActionListener(e -> cardLayout.show(contentPanel, "KASIR"));

        // Muat data awal dashboard saat aplikasi dibuka
        dashboardPanel.loadData();
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; margin: 10,14,10,14");
        return btn;
    }
}