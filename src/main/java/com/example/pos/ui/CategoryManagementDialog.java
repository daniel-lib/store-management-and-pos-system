package com.example.pos.ui;

import com.example.pos.dto.SubCategoryDTO;
import com.example.pos.dto.TopLevelCategoryDTO;
import com.example.pos.service.CategoryService;
import com.example.pos.util.SecurityContext;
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
public class CategoryManagementDialog extends JDialog {
    private final CategoryService categoryService;
    
    private JTable topCategoryTable;
    private JTable subCategoryTable;
    private DefaultTableModel topCategoryModel;
    private DefaultTableModel subCategoryModel;

    public void showDialog(Frame parent) {
        if (!SecurityContext.hasPrivilege("ITEM_REGISTER")) {
            JOptionPane.showMessageDialog(parent, "You do not have permission to manage categories",
                "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Clear previous content
        getContentPane().removeAll();
        
        setTitle("Category Management");
        setModal(true);
        setSize(800, 600);
        setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Top-level categories panel
        JPanel topPanel = createTopCategoryPanel();
        mainPanel.add(topPanel);
        
        // Sub-categories panel
        JPanel subPanel = createSubCategoryPanel();
        mainPanel.add(subPanel);
        
        add(mainPanel);
        
        // Load data
        loadTopCategories();
        
        revalidate();
        repaint();
        setVisible(true);
    }

    private JPanel createTopCategoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Top-Level Categories"));
        
        // Table
        String[] columns = {"ID", "Name"};
        topCategoryModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        topCategoryTable = new JTable(topCategoryModel);
        topCategoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSubCategories();
            }
        });
        JScrollPane scrollPane = new JScrollPane(topCategoryTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addTopCategory());
        buttonPanel.add(addButton);
        
        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteTopCategory());
        buttonPanel.add(deleteButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private JPanel createSubCategoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Sub-Categories"));
        
        // Table
        String[] columns = {"ID", "Name", "Parent"};
        subCategoryModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        subCategoryTable = new JTable(subCategoryModel);
        JScrollPane scrollPane = new JScrollPane(subCategoryTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addSubCategory());
        buttonPanel.add(addButton);
        
        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteSubCategory());
        buttonPanel.add(deleteButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private void loadTopCategories() {
        topCategoryModel.setRowCount(0);
        List<TopLevelCategoryDTO> categories = categoryService.getAllTopLevelCategories();
        for (TopLevelCategoryDTO category : categories) {
            topCategoryModel.addRow(new Object[]{category.getId(), category.getName()});
        }
    }

    private void loadSubCategories() {
        subCategoryModel.setRowCount(0);
        int selectedRow = topCategoryTable.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }
        
        Long topCategoryId = (Long) topCategoryTable.getValueAt(selectedRow, 0);
        String topCategoryName = (String) topCategoryTable.getValueAt(selectedRow, 1);
        
        List<SubCategoryDTO> subCategories = categoryService.getSubCategories(topCategoryId);
        for (SubCategoryDTO subCategory : subCategories) {
            subCategoryModel.addRow(new Object[]{
                subCategory.getId(),
                subCategory.getName(),
                topCategoryName
            });
        }
    }

    private void addTopCategory() {
        String name = JOptionPane.showInputDialog(this, "Enter top-level category name:");
        if (name != null && !name.trim().isEmpty()) {
            try {
                categoryService.createTopLevelCategory(name.trim());
                loadTopCategories();
                JOptionPane.showMessageDialog(this, "Category created successfully!");
            } catch (Exception e) {
                log.error("Failed to create category", e);
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void addSubCategory() {
        int selectedRow = topCategoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a top-level category first.");
            return;
        }
        
        Long topCategoryId = (Long) topCategoryTable.getValueAt(selectedRow, 0);
        String name = JOptionPane.showInputDialog(this, "Enter sub-category name:");
        
        if (name != null && !name.trim().isEmpty()) {
            try {
                categoryService.createSubCategory(name.trim(), topCategoryId);
                loadSubCategories();
                JOptionPane.showMessageDialog(this, "Sub-category created successfully!");
            } catch (Exception e) {
                log.error("Failed to create sub-category", e);
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteTopCategory() {
        int selectedRow = topCategoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a category to delete.");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this category? This will also delete all sub-categories and items.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, "Delete functionality not yet implemented.",
                "Not Implemented", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void deleteSubCategory() {
        int selectedRow = subCategoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a sub-category to delete.");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this sub-category? This will also delete all items in it.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, "Delete functionality not yet implemented.",
                "Not Implemented", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
