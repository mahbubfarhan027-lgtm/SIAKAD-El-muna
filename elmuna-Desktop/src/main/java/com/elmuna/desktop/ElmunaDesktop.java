package com.elmuna.desktop;

import com.elmuna.desktop.ui.MainFrame;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class ElmunaDesktop {

    public static void main(String[] args) {
        System.setProperty("sun.java2d.uiScale", "2");

        // Aktifkan FlatLaf terlebih dahulu
        FlatLightLaf.setup();

        // Atur ukuran font global langsung (ganti 15 ke 14 atau 16 sesuai selera)
        UIManager.put("defaultFont", new Font("SansSerif", Font.PLAIN, 16));
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);

        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}