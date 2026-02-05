package com.example.pos.ui;

import com.example.pos.dto.UserDTO;
import com.example.pos.entity.User;
import com.example.pos.repository.UserRepository;
import com.example.pos.service.UserService;
import com.example.pos.util.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoginDialog extends JDialog {
    private final UserService userService;
    private final UserRepository userRepository;
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private boolean authenticated = false;

    public boolean showDialog(Frame parent) {
        setTitle("Login");
        setModal(true);
        setSize(400, 250);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Title
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Please login to continue", SwingConstants.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        mainPanel.add(titleLabel, gbc);
        
        // Username
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        mainPanel.add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        mainPanel.add(passwordField, gbc);
        
        // Buttons
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> performLogin());
        buttonPanel.add(loginButton);
        
        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));
        buttonPanel.add(exitButton);
        
        mainPanel.add(buttonPanel, gbc);
        
        // Enter key triggers login
        passwordField.addActionListener(e -> performLogin());
        
        add(mainPanel);
        setVisible(true);
        
        return authenticated;
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password are required",
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            UserDTO userDTO = userService.authenticate(username, password);
            
            // Load full user entity for SecurityContext
            User user = userRepository.findById(userDTO.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            SecurityContext.setCurrentUser(user);
            log.info("User logged in: {}", username);
            
            authenticated = true;
            dispose();
        } catch (Exception e) {
            log.error("Login failed for user: {}", username, e);
            JOptionPane.showMessageDialog(this, e.getMessage(),
                "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }
}
