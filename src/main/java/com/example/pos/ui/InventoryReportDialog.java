package com.example.pos.ui;

import com.example.pos.dto.InventoryReportDTO;
import com.example.pos.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryReportDialog extends JDialog {
    private final StockService stockService;
    
    private JTable reportTable;

    public void showDialog(Frame parent) {
        setTitle("Inventory Report");
        setModal(true);
        setSize(900, 600);
        setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Report table
        String[] columns = {"Item ID", "Item Name", "Category", "Total Batches", "Total Balance", "Total Value"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reportTable = new JTable(tableModel);
        loadReport();
        
        JScrollPane scrollPane = new JScrollPane(reportTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadReport());
        buttonPanel.add(refreshButton);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
    }

    private void loadReport() {
        DefaultTableModel model = (DefaultTableModel) reportTable.getModel();
        model.setRowCount(0);
        
        try {
            List<InventoryReportDTO> report = stockService.getInventoryReport(null);
            for (InventoryReportDTO item : report) {
                model.addRow(new Object[]{
                    item.getItemId(),
                    item.getItemName(),
                    item.getCategoryName(),
                    item.getTotalBatches(),
                    item.getTotalBalance(),
                    String.format("$%.2f", item.getTotalValue())
                });
            }
        } catch (Exception e) {
            log.error("Failed to load inventory report", e);
            JOptionPane.showMessageDialog(this, "Failed to load report: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
