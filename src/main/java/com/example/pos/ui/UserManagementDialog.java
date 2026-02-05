package com.example.pos.ui;

import com.example.pos.dto.UserCreationRequest;
import com.example.pos.dto.UserDTO;
import com.example.pos.service.UserService;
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
public class UserManagementDialog extends JDialog {
    private final UserService userService;
    
    private JTable userTable;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;

    public void showDialog(Frame parent) {
        if (!SecurityContext.hasPrivilege("MANAGE_USERS")) {
            JOptionPane.showMessageDialog(parent, "You do not have permission to manage users",
                "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        setTitle("User Management");
        setModal(true);
        setSize(800, 600);
        setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // User table
        String[] columns = {"ID", "Username", "Role", "Active"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(tableModel);
        loadUsers();
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Create New User"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1;
        usernameField = new JTextField(15);
        formPanel.add(usernameField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 1;
        passwordField = new JPasswordField(15);
        formPanel.add(passwordField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Role:"), gbc);
        
        gbc.gridx = 1;
        roleCombo = new JComboBox<>(new String[]{"OWNER", "CASHIER"});
        formPanel.add(roleCombo, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JButton createButton = new JButton("Create User");
        createButton.addActionListener(e -> createUser());
        formPanel.add(createButton, gbc);
        
        mainPanel.add(formPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
    }

    private void loadUsers() {
        DefaultTableModel model = (DefaultTableModel) userTable.getModel();
        model.setRowCount(0);
        
        try {
            List<UserDTO> users = userService.getAllUsers();
            for (UserDTO user : users) {
                model.addRow(new Object[]{
                    user.getId(),
                    user.getUsername(),
                    user.getRoleName(),
                    user.isActive() ? "Yes" : "No"
                });
            }
        } catch (Exception e) {
            log.error("Failed to load users", e);
        }
    }

    private void createUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password are required",
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            UserCreationRequest request = new UserCreationRequest();
            request.setUsername(username);
            request.setPassword(password);
            request.setRoleId(1L); // Default role
            
            userService.createUser(request);
            
            JOptionPane.showMessageDialog(this, "User created successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            loadUsers();
            usernameField.setText("");
            passwordField.setText("");
            
        } catch (Exception e) {
            log.error("Failed to create user", e);
            JOptionPane.showMessageDialog(this, "Failed to create user: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
