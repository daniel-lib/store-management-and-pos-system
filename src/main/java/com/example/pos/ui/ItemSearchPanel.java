package com.example.pos.ui;

import com.example.pos.dto.ItemDTO;
import com.example.pos.dto.StockBatchDTO;
import com.example.pos.service.ItemService;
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
public class ItemSearchPanel extends JPanel {
    private final ItemService itemService;
    private final StockService stockService;
    
    private JTextField searchField;
    private JTable batchTable;
    private ItemDTO selectedItem;

    public void initialize() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search (Barcode/Name):"));
        searchField = new JTextField(20);
        searchPanel.add(searchField);
        
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> performSearch());
        searchPanel.add(searchButton);
        
        JButton showAllButton = new JButton("Show All");
        showAllButton.addActionListener(e -> loadAllItems());
        searchPanel.add(showAllButton);
        
        add(searchPanel, BorderLayout.NORTH);
        
        // Items table
        String[] columns = {"Item ID", "Name", "Category", "Barcode", "Total Stock"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        batchTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(batchTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Enter key triggers search
        searchField.addActionListener(e -> performSearch());
        
        // Load all items initially
        loadAllItems();
    }
    
    private void loadAllItems() {
        DefaultTableModel model = (DefaultTableModel) batchTable.getModel();
        model.setRowCount(0);
        
        List<ItemDTO> items = itemService.getAllItems();
        
        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No items registered yet. Please register items first.",
                "No Items", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        for (ItemDTO item : items) {
            // Get total stock for this item
            List<StockBatchDTO> batches = stockService.getAvailableBatches(item.getId());
            int totalStock = batches.stream().mapToInt(StockBatchDTO::getCurrentBalance).sum();
            
            model.addRow(new Object[]{
                item.getId(),
                item.getName(),
                item.getCategoryName(),
                item.getBarcode() != null ? item.getBarcode() : "N/A",
                totalStock
            });
        }
    }

    private void performSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            return;
        }
        
        // Try barcode first
        ItemDTO item = itemService.findByBarcode(query);
        
        // If not found, try name search
        if (item == null) {
            List<ItemDTO> items = itemService.searchByName(query);
            if (items.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No items found",
                    "Search Result", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            item = items.get(0); // Take first match
        }
        
        selectedItem = item;
        loadBatches();
    }

    private void loadBatches() {
        DefaultTableModel model = (DefaultTableModel) batchTable.getModel();
        model.setRowCount(0);
        
        List<StockBatchDTO> batches = stockService.getAvailableBatches(selectedItem.getId());
        
        if (batches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Item out of stock",
                "Stock Status", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        for (StockBatchDTO batch : batches) {
            model.addRow(new Object[]{
                batch.getId(),
                batch.getBatchIdentifier(),
                batch.getSellingPrice(),
                batch.getCurrentBalance()
            });
        }
    }

    public StockBatchDTO getSelectedBatch() {
        int selectedRow = batchTable.getSelectedRow();
        if (selectedRow == -1) {
            return null;
        }
        
        Long batchId = (Long) batchTable.getValueAt(selectedRow, 0);
        return stockService.getBatchById(batchId);
    }
}
