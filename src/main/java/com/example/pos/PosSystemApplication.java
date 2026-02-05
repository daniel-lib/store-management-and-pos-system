package com.example.pos;

import com.example.pos.dto.RoleDTO;
import com.example.pos.dto.UserCreationRequest;
import com.example.pos.dto.UserDTO;
import com.example.pos.service.ConfigurationService;
import com.example.pos.service.UserService;
import com.example.pos.ui.LoginDialog;
import com.example.pos.ui.MainApplicationFrame;
import com.example.pos.ui.StoreInitializationDialog;
import com.example.pos.util.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;
import java.util.List;

@SpringBootApplication
@Slf4j
public class PosSystemApplication {

    public static void main(String[] args) {
        log.info("Starting POS System Application");
        
        // Add shutdown hook for cleanup
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutting down POS System Application");
            SecurityContext.clear();
        }));
        
        // Initialize Spring context
        ConfigurableApplicationContext context = new SpringApplicationBuilder(PosSystemApplication.class)
            .headless(false)
            .run(args);
        
        // Run UI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                ConfigurationService configService = context.getBean(ConfigurationService.class);
                UserService userService = context.getBean(UserService.class);
                StoreInitializationDialog initDialog = context.getBean(StoreInitializationDialog.class);
                LoginDialog loginDialog = context.getBean(LoginDialog.class);
                MainApplicationFrame mainFrame = context.getBean(MainApplicationFrame.class);
                
                // Check if setup is completed
                if (!configService.isSetupCompleted()) {
                    log.info("Store not initialized, showing initialization dialog");
                    boolean completed = initDialog.showDialog(null);
                    if (!completed) {
                        log.warn("Store initialization cancelled, exiting");
                        System.exit(0);
                    }
                }
                
                // Check if auth is enabled
                List<UserDTO> users = userService.getAllUsers();
                
                if (users.isEmpty()) {
                    // No users exist - create default admin user
                    log.info("No users found, creating default admin user");
                    try {
                        // Get OWNER role
                        List<RoleDTO> roles = userService.getAllRoles();
                        RoleDTO ownerRole = roles.stream()
                            .filter(r -> r.getRoleName().equals("OWNER"))
                            .findFirst()
                            .orElseThrow(() -> new RuntimeException("OWNER role not found"));
                        
                        // Create default admin user
                        UserCreationRequest adminRequest = new UserCreationRequest();
                        adminRequest.setUsername("admin");
                        adminRequest.setPassword("admin");
                        adminRequest.setRoleId(ownerRole.getId());
                        
                        UserDTO adminUser = userService.createUserWithoutAuth(adminRequest);
                        log.info("Default admin user created");
                        
                        // Auto-login as admin
                        UserDTO authenticated = userService.authenticate("admin", "admin");
                        SecurityContext.setCurrentUser(userService.getUserEntityById(authenticated.getId()));
                        log.info("Auto-logged in as admin");
                        
                        JOptionPane.showMessageDialog(null,
                            "Default admin user created.\nUsername: admin\nPassword: admin\n\nPlease change the password after first login!",
                            "Default User Created",
                            JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        log.error("Failed to create default admin user", e);
                        JOptionPane.showMessageDialog(null,
                            "Failed to create default admin user: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                        System.exit(1);
                    }
                } else {
                    // Users exist - check if auth is required
                    boolean authRequired = users.stream().anyMatch(user -> user.isActive());
                    
                    if (authRequired) {
                        log.info("Authentication required, showing login dialog");
                        boolean authenticated = loginDialog.showDialog(null);
                        if (!authenticated) {
                            log.warn("Authentication failed, exiting");
                            System.exit(0);
                        }
                    }
                }
                
                // Display main application frame
                mainFrame.initializeUI();
                mainFrame.display();
                
                log.info("POS System Application started successfully");
                
            } catch (Exception e) {
                log.error("Failed to start application", e);
                JOptionPane.showMessageDialog(null, 
                    "Failed to start application: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
