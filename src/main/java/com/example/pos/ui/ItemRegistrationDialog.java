package com.example.pos.ui;

import com.example.pos.dto.ItemDTO;
import com.example.pos.dto.ItemRegistrationRequest;
import com.example.pos.dto.SubCategoryDTO;
import com.example.pos.dto.TopLevelCategoryDTO;
import com.example.pos.service.CategoryService;
import com.example.pos.service.ItemService;
import com.example.pos.util.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ItemRegistrationDialog extends JDialog {
    private final ItemService itemService;
    private final CategoryService categoryService;
    
    private JTextField nameField;
    private JTextField barcodeField;
    private JTextField qrCodeField;
    private JComboBox<TopLevelCategoryDTO> topLevelCategoryCombo;
    private JComboBox<SubCategoryDTO> subCategoryCombo;
    private JTextArea descriptionArea;

    public void showDialog(Frame parent) {
        // Authorization check
        if (!SecurityContext.hasPrivilege("ITEM_REGISTER")) {
            JOptionPane.showMessageDialog(parent, "You do not have permission to register items",
                "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Clear previous content
        getContentPane().removeAll();
        
        setTitle("Register Item");
        setModal(true);
        setSize(600, 500);
        setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(new JLabel("Item Name:*"), gbc);
        
        gbc.gridx = 1;
        nameField = new JTextField(20);
        mainPanel.add(nameField, gbc);
        
        // Barcode
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Barcode:"), gbc);
        
        gbc.gridx = 1;
        barcodeField = new JTextField(20);
        mainPanel.add(barcodeField, gbc);
        
        // QR Code
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("QR Code:"), gbc);
        
        gbc.gridx = 1;
        qrCodeField = new JTextField(20);
        mainPanel.add(qrCodeField, gbc);
        
        // Top Level Category
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("Top Category:*"), gbc);
        
        gbc.gridx = 1;
        topLevelCategoryCombo = new JComboBox<>();
        topLevelCategoryCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof TopLevelCategoryDTO) {
                    setText(((TopLevelCategoryDTO) value).getName());
                }
                return this;
            }
        });
        loadTopLevelCategories();
        topLevelCategoryCombo.addActionListener(e -> loadSubCategories());
        mainPanel.add(topLevelCategoryCombo, gbc);
        
        // Sub Category
        gbc.gridx = 0;
        gbc.gridy = 4;
        mainPanel.add(new JLabel("Sub Category:*"), gbc);
        
        gbc.gridx = 1;
        subCategoryCombo = new JComboBox<>();
        subCategoryCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof SubCategoryDTO) {
                    setText(((SubCategoryDTO) value).getName());
                }
                return this;
            }
        });
        mainPanel.add(subCategoryCombo, gbc);
        
        // Description
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        mainPanel.add(new JLabel("Description:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        mainPanel.add(scrollPane, gbc);
        
        // Buttons
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> saveItem());
        buttonPanel.add(saveButton);
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);
        
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
        revalidate();
        repaint();
        setVisible(true);
    }

    private void loadTopLevelCategories() {
        topLevelCategoryCombo.removeAllItems();
        List<TopLevelCategoryDTO> categories = categoryService.getAllTopLevelCategories();
        
        if (categories.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No categories found. Please create categories first using 'Manage Categories'.",
                "No Categories", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        for (TopLevelCategoryDTO category : categories) {
            topLevelCategoryCombo.addItem(category);
        }
        
        // Automatically load subcategories for the first category
        if (!categories.isEmpty()) {
            loadSubCategories();
        }
    }

    private void loadSubCategories() {
        subCategoryCombo.removeAllItems();
        TopLevelCategoryDTO selected = (TopLevelCategoryDTO) topLevelCategoryCombo.getSelectedItem();
        if (selected != null) {
            List<SubCategoryDTO> subCategories = categoryService.getSubCategories(selected.getId());
            for (SubCategoryDTO subCategory : subCategories) {
                subCategoryCombo.addItem(subCategory);
            }
        }
    }

    private void saveItem() {
        String name = nameField.getText().trim();
        String barcode = barcodeField.getText().trim();
        String qrCode = qrCodeField.getText().trim();
        String description = descriptionArea.getText().trim();
        SubCategoryDTO category = (SubCategoryDTO) subCategoryCombo.getSelectedItem();
        
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Item name is required",
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (category == null) {
            JOptionPane.showMessageDialog(this, "Category is required",
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            // Check for duplicate
            if (itemService.existsByNameAndCategory(name, category.getId())) {
                int result = JOptionPane.showConfirmDialog(this,
                    "Item already exists in this category. Would you like to restock?",
                    "Duplicate Item", JOptionPane.YES_NO_OPTION);
                
                if (result == JOptionPane.YES_OPTION) {
                    // Open restocking dialog
                    JOptionPane.showMessageDialog(this, "Restocking feature - To be implemented");
                    dispose();
                }
                return;
            }
            
            ItemRegistrationRequest request = new ItemRegistrationRequest();
            request.setName(name);
            request.setBarcode(barcode.isEmpty() ? null : barcode);
            request.setQrCode(qrCode.isEmpty() ? null : qrCode);
            request.setCategoryId(category.getId());
            request.setDescription(description.isEmpty() ? null : description);
            
            ItemDTO item = itemService.registerItem(request);
            log.info("Item registered: {}", item.getName());
            
            JOptionPane.showMessageDialog(this, "Item registered successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            // Clear form for next entry
            nameField.setText("");
            barcodeField.setText("");
            qrCodeField.setText("");
            descriptionArea.setText("");
            nameField.requestFocus();
            
        } catch (Exception e) {
            log.error("Failed to register item", e);
            JOptionPane.showMessageDialog(this, "Failed to register item: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
