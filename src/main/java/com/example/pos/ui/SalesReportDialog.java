package com.example.pos.ui;

import com.example.pos.dto.SaleReportDTO;
import com.example.pos.service.SalesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class SalesReportDialog extends JDialog {
    private final SalesService salesService;
    
    private JTable reportTable;
    private JTextField startDateField;
    private JTextField endDateField;
    private JLabel totalRevenueLabel;

    public void showDialog(Frame parent) {
        setTitle("Sales Report");
        setModal(true);
        setSize(1000, 600);
        setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        startDateField = new JTextField(10);
        startDateField.setText(LocalDate.now().minusDays(30).toString());
        filterPanel.add(startDateField);
        
        filterPanel.add(new JLabel("End Date:"));
        endDateField = new JTextField(10);
        endDateField.setText(LocalDate.now().toString());
        filterPanel.add(endDateField);
        
        JButton filterButton = new JButton("Filter");
        filterButton.addActionListener(e -> loadReport());
        filterPanel.add(filterButton);
        
        mainPanel.add(filterPanel, BorderLayout.NORTH);
        
        // Report table
        String[] columns = {"Sale ID", "Date", "Cashier", "Total Amount", "Item Count", "Payment Method"};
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
        
        // Summary panel
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalRevenueLabel = new JLabel("Total Revenue: $0.00");
        totalRevenueLabel.setFont(totalRevenueLabel.getFont().deriveFont(Font.BOLD, 14f));
        summaryPanel.add(totalRevenueLabel);
        
        mainPanel.add(summaryPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
    }

    private void loadReport() {
        DefaultTableModel model = (DefaultTableModel) reportTable.getModel();
        model.setRowCount(0);
        
        try {
            LocalDate startDate = LocalDate.parse(startDateField.getText());
            LocalDate endDate = LocalDate.parse(endDateField.getText());
            
            List<SaleReportDTO> report = salesService.getSalesReport(startDate, endDate);
            
            double totalRevenue = 0.0;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            
            for (SaleReportDTO sale : report) {
                model.addRow(new Object[]{
                    sale.getSaleId(),
                    sale.getSaleDate().format(formatter),
                    sale.getCashierName(),
                    String.format("$%.2f", sale.getTotalAmount()),
                    sale.getItemCount(),
                    sale.getPaymentMethod()
                });
                totalRevenue += sale.getTotalAmount();
            }
            
            totalRevenueLabel.setText(String.format("Total Revenue: $%.2f", totalRevenue));
            
        } catch (Exception e) {
            log.error("Failed to load sales report", e);
            JOptionPane.showMessageDialog(this, "Failed to load report: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
