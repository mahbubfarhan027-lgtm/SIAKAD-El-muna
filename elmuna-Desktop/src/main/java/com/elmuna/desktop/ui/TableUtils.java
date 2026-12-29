package com.elmuna.desktop.ui;

import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public final class TableUtils {

    private TableUtils() {}

    /**
     * Menyesuaikan lebar setiap kolom secara otomatis agar sesuai dengan teks
     * terpanjang (header maupun isi baris) sehingga tidak terpotong menjadi "...".
     */
    public static void autoFitColumns(JTable table, int extraPadding) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        TableColumnModel colModel = table.getColumnModel();

        for (int col = 0; col < table.getColumnCount(); col++) {
            TableColumn column = colModel.getColumn(col);

            // Hitung lebar header
            TableCellRenderer headerRenderer = column.getHeaderRenderer();
            if (headerRenderer == null) {
                headerRenderer = table.getTableHeader().getDefaultRenderer();
            }
            Component headerComp = headerRenderer.getTableCellRendererComponent(
                    table, column.getHeaderValue(), false, false, 0, col);
            int maxWidth = headerComp.getPreferredSize().width;

            // Hitung lebar seluruh baris data
            for (int row = 0; row < table.getRowCount(); row++) {
                TableCellRenderer cellRenderer = table.getCellRenderer(row, col);
                Component comp = table.prepareRenderer(cellRenderer, row, col);
                maxWidth = Math.max(maxWidth, comp.getPreferredSize().width);
            }

            int finalWidth = Math.max(60, maxWidth + extraPadding);
            column.setPreferredWidth(finalWidth);
            column.setMinWidth(Math.min(finalWidth, 80));
        }
    }
}