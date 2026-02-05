package com.example.pos.ui;

import com.example.pos.dto.ItemDTO;
import com.example.pos.dto.SaleCheckoutRequest;
import com.example.pos.dto.StockBatchDTO;
import com.example.pos.service.ItemService;
import com.example.pos.service.SalesService;
import com.example.pos.service.StockService;
import com.example.pos.util.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CheckoutCartPanel extends JPanel {
    private final SalesService salesService;
    private final ItemService itemService;
    private final StockService stockService;
    
    private JTextField searchField;
    private JTable searchResultsTable;
    private JTable cartTable;
    private JLabel subtotalLabel;
    private JLabel totalLabel;
    private JButton markAsPaidButton;
    private List<CartRow> cartItems = new ArrayList<>();

    public void initialize() {
        // Authorization check
        if (!SecurityContext.hasPrivilege("PROCESS_SALE")) {
            add(new JLabel("You do not have permission to process sales", SwingConstants.CENTER));
            return;
        }
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Main split pane (70% search results, 30% cart)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.7);
        splitPane.setDividerLocation(0.7);
        
        // Left panel - Search and results
        JPanel leftPanel = createSearchPanel();
        splitPane.setLeftComponent(leftPanel);
        
        // Right panel - Cart
        JPanel rightPanel = createCartPanel();
        splitPane.setRightComponent(rightPanel);
        
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Search Items"));
        
        // Search bar at top
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Search:"));
        searchField = new JTextField(30);
        searchBar.add(searchField);
        
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> performSearch());
        searchBar.add(searchButton);
        
        JButton showAllButton = new JButton("Show All");
        showAllButton.addActionListener(e -> loadAllItems());
        searchBar.add(showAllButton);
        
        panel.add(searchBar, BorderLayout.NORTH);
        
        // Search results table
        String[] columns = {"Item ID", "Item Name", "Category", "Barcode", "Available Stock"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        searchResultsTable = new JTable(tableModel);
        searchResultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Double-click to add to cart
        searchResultsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    addSelectedItemToCart();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(searchResultsTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Add to cart button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addToCartButton = new JButton("Add to Cart");
        addToCartButton.addActionListener(e -> addSelectedItemToCart());
        buttonPanel.add(addToCartButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Enter key triggers search
        searchField.addActionListener(e -> performSearch());
        
        // Load all items initially
        loadAllItems();
        
        return panel;
    }

    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Shopping Cart"));
        
        // Cart table
        String[] columns = {"Item", "Batch", "Price", "Qty", "Subtotal"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3; // Only quantity is editable
            }
        };
        cartTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(cartTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom panel with totals and buttons
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        
        // Totals panel
        JPanel totalsPanel = new JPanel(new GridLayout(2, 1));
        subtotalLabel = new JLabel("Subtotal: $0.00");
        totalLabel = new JLabel("Total: $0.00");
        totalsPanel.add(subtotalLabel);
        totalsPanel.add(totalLabel);
        bottomPanel.add(totalsPanel, BorderLayout.NORTH);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        
        JButton removeButton = new JButton("Remove Item");
        removeButton.addActionListener(e -> removeSelectedItem());
        buttonsPanel.add(removeButton);
        
        markAsPaidButton = new JButton("Mark as Paid");
        markAsPaidButton.setEnabled(false);
        markAsPaidButton.addActionListener(e -> processSale());
        buttonsPanel.add(markAsPaidButton);
        
        bottomPanel.add(buttonsPanel, BorderLayout.SOUTH);
        
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private void loadAllItems() {
        DefaultTableModel model = (DefaultTableModel) searchResultsTable.getModel();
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
            loadAllItems();
            return;
        }
        
        DefaultTableModel model = (DefaultTableModel) searchResultsTable.getModel();
        model.setRowCount(0);
        
        List<ItemDTO> results = new ArrayList<>();
        
        // First, search by item name
        List<ItemDTO> nameMatches = itemService.searchByName(query);
        results.addAll(nameMatches);
        
        // Then, search by category name
        List<ItemDTO> allItems = itemService.getAllItems();
        for (ItemDTO item : allItems) {
            if (item.getCategoryName().toLowerCase().contains(query.toLowerCase()) 
                && !results.contains(item)) {
                results.add(item);
            }
        }
        
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No items found matching: " + query,
                "Search Result", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Display results
        for (ItemDTO item : results) {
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

    private void addSelectedItemToCart() {
        int selectedRow = searchResultsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to add to cart.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Long itemId = (Long) searchResultsTable.getValueAt(selectedRow, 0);
        String itemName = (String) searchResultsTable.getValueAt(selectedRow, 1);
        
        // Get available batches for this item
        List<StockBatchDTO> batches = stockService.getAvailableBatches(itemId);
        
        if (batches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Item is out of stock.",
                "Out of Stock", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // If multiple batches, let user select
        StockBatchDTO selectedBatch;
        if (batches.size() == 1) {
            selectedBatch = batches.get(0);
        } else {
            String[] batchOptions = batches.stream()
                .map(b -> b.getBatchIdentifier() + " - $" + b.getSellingPrice() + " (Stock: " + b.getCurrentBalance() + ")")
                .toArray(String[]::new);
            
            String selected = (String) JOptionPane.showInputDialog(
                this,
                "Select batch:",
                "Select Batch",
                JOptionPane.QUESTION_MESSAGE,
                null,
                batchOptions,
                batchOptions[0]);
            
            if (selected == null) {
                return;
            }
            
            int batchIndex = java.util.Arrays.asList(batchOptions).indexOf(selected);
            selectedBatch = batches.get(batchIndex);
        }
        
        // Ask for quantity
        String qtyStr = JOptionPane.showInputDialog(this, 
            "Enter quantity (Available: " + selectedBatch.getCurrentBalance() + "):",
            "1");
        
        if (qtyStr == null) {
            return;
        }
        
        try {
            int quantity = Integer.parseInt(qtyStr);
            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than 0.",
                    "Invalid Quantity", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (quantity > selectedBatch.getCurrentBalance()) {
                JOptionPane.showMessageDialog(this, "Insufficient stock. Available: " + selectedBatch.getCurrentBalance(),
                    "Insufficient Stock", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            addToCart(selectedBatch.getId(), itemName, selectedBatch.getBatchIdentifier(), 
                     selectedBatch.getSellingPrice(), quantity);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid quantity entered.",
                "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void addToCart(Long batchId, String itemName, String batchIdentifier, double price, int quantity) {
        // Check if same batch already in cart
        for (CartRow row : cartItems) {
            if (row.batchId.equals(batchId)) {
                row.quantity += quantity;
                refreshTable();
                return;
            }
        }
        
        // Add new row
        cartItems.add(new CartRow(batchId, itemName, batchIdentifier, price, quantity));
        refreshTable();
    }

    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) cartTable.getModel();
        model.setRowCount(0);
        
        double subtotal = 0.0;
        for (CartRow row : cartItems) {
            double rowSubtotal = row.price * row.quantity;
            model.addRow(new Object[]{
                row.itemName,
                row.batchIdentifier,
                String.format("$%.2f", row.price),
                row.quantity,
                String.format("$%.2f", rowSubtotal)
            });
            subtotal += rowSubtotal;
        }
        
        subtotalLabel.setText(String.format("Subtotal: $%.2f", subtotal));
        totalLabel.setText(String.format("Total: $%.2f", subtotal));
        
        markAsPaidButton.setEnabled(!cartItems.isEmpty());
    }

    private void removeSelectedItem() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow != -1) {
            cartItems.remove(selectedRow);
            refreshTable();
        }
    }

    private void processSale() {
        if (cartItems.isEmpty()) {
            return;
        }
        
        try {
            SaleCheckoutRequest request = new SaleCheckoutRequest();
            request.setPaymentMethod("CASH");
            
            List<SaleCheckoutRequest.CartItemRequest> items = new ArrayList<>();
            for (CartRow row : cartItems) {
                SaleCheckoutRequest.CartItemRequest item = new SaleCheckoutRequest.CartItemRequest();
                item.setBatchId(row.batchId);
                item.setQuantity(row.quantity);
                items.add(item);
            }
            request.setCartItems(items);
            
            salesService.processSale(request);
            
            JOptionPane.showMessageDialog(this, "Sale processed successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            // Clear cart
            cartItems.clear();
            refreshTable();
            
            // Refresh search results to show updated stock
            if (searchField.getText().trim().isEmpty()) {
                loadAllItems();
            } else {
                performSearch();
            }
            
        } catch (Exception e) {
            log.error("Failed to process sale", e);
            JOptionPane.showMessageDialog(this, "Failed to process sale: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class CartRow {
        Long batchId;
        String itemName;
        String batchIdentifier;
        double price;
        int quantity;

        CartRow(Long batchId, String itemName, String batchIdentifier, double price, int quantity) {
            this.batchId = batchId;
            this.itemName = itemName;
            this.batchIdentifier = batchIdentifier;
            this.price = price;
            this.quantity = quantity;
        }
    }
}
