package com.example.pos.ui;

import com.example.pos.dto.StoreConfigDTO;
import com.example.pos.dto.StoreInitializationRequest;
import com.example.pos.service.ConfigurationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;

@Component
@RequiredArgsConstructor
@Slf4j
public class StoreInitializationDialog extends JDialog {
    private final ConfigurationService configService;
    
    private JTextField storeNameField;
    private JTextField windowTitleField;
    private JTextField currencyField;
    private JLabel logoLabel;
    private byte[] logoBytes;
    private boolean completed = false;

    public boolean showDialog(Frame parent) {
        setTitle("Store Initialization");
        setModal(true);
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Store Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(new JLabel("Store Name:"), gbc);
        
        gbc.gridx = 1;
        storeNameField = new JTextField(20);
        mainPanel.add(storeNameField, gbc);
        
        // Window Title
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Window Title:"), gbc);
        
        gbc.gridx = 1;
        windowTitleField = new JTextField(20);
        mainPanel.add(windowTitleField, gbc);
        
        // Currency
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Currency:"), gbc);
        
        gbc.gridx = 1;
        currencyField = new JTextField(20);
        currencyField.setText("ETB");
        mainPanel.add(currencyField, gbc);
        
        // Logo
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("Logo:"), gbc);
        
        gbc.gridx = 1;
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        logoLabel = new JLabel("No logo selected");
        JButton browseButton = new JButton("Browse...");
        browseButton.addActionListener(e -> selectLogo());
        logoPanel.add(logoLabel);
        logoPanel.add(browseButton);
        mainPanel.add(logoPanel, gbc);
        
        // Buttons
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> saveConfiguration());
        buttonPanel.add(saveButton);
        
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
        setVisible(true);
        
        return completed;
    }

    private void selectLogo() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Image files", "jpg", "jpeg", "png", "gif"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                logoBytes = Files.readAllBytes(file.toPath());
                logoLabel.setText(file.getName());
                log.info("Logo selected: {}", file.getName());
            } catch (Exception e) {
                log.error("Failed to read logo file", e);
                JOptionPane.showMessageDialog(this, "Failed to read logo file: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveConfiguration() {
        String storeName = storeNameField.getText().trim();
        String windowTitle = windowTitleField.getText().trim();
        String currency = currencyField.getText().trim();
        
        if (storeName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Store name is required",
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            StoreInitializationRequest request = new StoreInitializationRequest();
            request.setStoreName(storeName);
            request.setWindowTitle(windowTitle.isEmpty() ? storeName : windowTitle);
            request.setCurrency(currency.isEmpty() ? "ETB" : currency);
            request.setLogoBlob(logoBytes);
            
            StoreConfigDTO config = configService.initializeStore(request);
            log.info("Store initialized: {}", config.getStoreName());
            
            completed = true;
            dispose();
        } catch (Exception e) {
            log.error("Failed to initialize store", e);
            JOptionPane.showMessageDialog(this, "Failed to initialize store: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
