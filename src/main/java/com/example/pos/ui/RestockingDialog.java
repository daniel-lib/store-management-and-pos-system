package com.example.pos.ui;

import com.example.pos.dto.ItemDTO;
import com.example.pos.dto.StockBatchDTO;
import com.example.pos.dto.StockBatchRequest;
import com.example.pos.service.ItemService;
import com.example.pos.service.StockService;
import com.example.pos.util.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestockingDialog extends JDialog {
    private final StockService stockService;
    private final ItemService itemService;
    
    private ItemDTO selectedItem;
    private JTable batchTable;
    private JTextField batchIdentifierField;
    private JTextField purchasePriceField;
    private JTextField sellingPriceField;
    private JTextField quantityField;
    private JTextField arrivalDateField;

    public void showDialog(Frame parent, Long itemId) {
        // Authorization check
        if (!SecurityContext.hasPrivilege("ITEM_RESTOCK")) {
            JOptionPane.showMessageDialog(parent, "You do not have permission to restock items",
                "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Load item
        List<ItemDTO> items = itemService.getAllItems();
        selectedItem = items.stream()
            .filter(i -> i.getId().equals(itemId))
            .findFirst()
            .orElse(null);
        
        if (selectedItem == null) {
            JOptionPane.showMessageDialog(parent, "Item not found",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        setTitle("Restock Item: " + selectedItem.getName());
        setModal(true);
        setSize(800, 600);
        setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Item info panel
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.add(new JLabel("Item: " + selectedItem.getName() + " | Category: " + selectedItem.getCategoryName()));
        mainPanel.add(infoPanel, BorderLayout.NORTH);
        
        // Existing batches table
        JPanel batchPanel = new JPanel(new BorderLayout());
        batchPanel.setBorder(BorderFactory.createTitledBorder("Existing Batches"));
        
        String[] columns = {"Batch ID", "Identifier", "Purchase Price", "Selling Price", "Original Qty", "Current Balance"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        batchTable = new JTable(tableModel);
        loadBatches();
        
        JScrollPane scrollPane = new JScrollPane(batchTable);
        scrollPane.setPreferredSize(new Dimension(750, 200));
        batchPanel.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(batchPanel, BorderLayout.CENTER);
        
        // New batch form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Batch"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Batch Identifier
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Batch Identifier:*"), gbc);
        
        gbc.gridx = 1;
        batchIdentifierField = new JTextField(15);
        formPanel.add(batchIdentifierField, gbc);
        
        // Purchase Price
        gbc.gridx = 2;
        formPanel.add(new JLabel("Purchase Price:*"), gbc);
        
        gbc.gridx = 3;
        purchasePriceField = new JTextField(10);
        formPanel.add(purchasePriceField, gbc);
        
        // Selling Price
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Selling Price:*"), gbc);
        
        gbc.gridx = 1;
        sellingPriceField = new JTextField(15);
        formPanel.add(sellingPriceField, gbc);
        
        // Quantity
        gbc.gridx = 2;
        formPanel.add(new JLabel("Quantity:*"), gbc);
        
        gbc.gridx = 3;
        quantityField = new JTextField(10);
        formPanel.add(quantityField, gbc);
        
        // Arrival Date
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Arrival Date (YYYY-MM-DD):"), gbc);
        
        gbc.gridx = 1;
        arrivalDateField = new JTextField(15);
        arrivalDateField.setText(LocalDate.now().toString());
        formPanel.add(arrivalDateField, gbc);
        
        // Buttons
        gbc.gridx = 2;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton addButton = new JButton("Add Batch");
        addButton.addActionListener(e -> addBatch());
        buttonPanel.add(addButton);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        
        formPanel.add(buttonPanel, gbc);
        
        mainPanel.add(formPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
    }

    private void loadBatches() {
        DefaultTableModel model = (DefaultTableModel) batchTable.getModel();
        model.setRowCount(0);
        
        List<StockBatchDTO> batches = stockService.getAvailableBatches(selectedItem.getId());
        for (StockBatchDTO batch : batches) {
            model.addRow(new Object[]{
                batch.getId(),
                batch.getBatchIdentifier(),
                batch.getPurchasePrice(),
                batch.getSellingPrice(),
                batch.getOriginalQuantity(),
                batch.getCurrentBalance()
            });
        }
    }

    private void addBatch() {
        String identifier = batchIdentifierField.getText().trim();
        String purchasePrice = purchasePriceField.getText().trim();
        String sellingPrice = sellingPriceField.getText().trim();
        String quantity = quantityField.getText().trim();
        String arrivalDate = arrivalDateField.getText().trim();
        
        if (identifier.isEmpty() || purchasePrice.isEmpty() || sellingPrice.isEmpty() || quantity.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All required fields must be filled",
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            StockBatchRequest request = new StockBatchRequest();
            request.setBatchIdentifier(identifier);
            request.setPurchasePrice(Double.parseDouble(purchasePrice));
            request.setSellingPrice(Double.parseDouble(sellingPrice));
            request.setQuantity(Integer.parseInt(quantity));
            request.setArrivalDate(arrivalDate.isEmpty() ? LocalDate.now() : LocalDate.parse(arrivalDate));
            
            StockBatchDTO batch = stockService.addBatch(selectedItem.getId(), request);
            log.info("Batch added: {}", batch.getBatchIdentifier());
            
            JOptionPane.showMessageDialog(this, "Batch added successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            // Refresh table
            loadBatches();
            
            // Clear form
            batchIdentifierField.setText("");
            purchasePriceField.setText("");
            sellingPriceField.setText("");
            quantityField.setText("");
            arrivalDateField.setText(LocalDate.now().toString());
            batchIdentifierField.requestFocus();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format",
                "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            log.error("Failed to add batch", e);
            JOptionPane.showMessageDialog(this, "Failed to add batch: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
