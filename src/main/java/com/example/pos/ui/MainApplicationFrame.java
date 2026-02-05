package com.example.pos.ui;

import com.example.pos.dto.ItemDTO;
import com.example.pos.dto.StoreConfigDTO;
import com.example.pos.service.*;
import com.example.pos.util.SecurityContext;
import com.formdev.flatlaf.FlatLightLaf;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class MainApplicationFrame extends JFrame {
    private final ConfigurationService configService;
    private final ItemService itemService;
    private final StockService stockService;
    private final SalesService salesService;
    private final UserService userService;
    private final CategoryService categoryService;

    // UI Components
    private final ItemRegistrationDialog itemRegistrationDialog;
    private final RestockingDialog restockingDialog;
    private final InventoryReportDialog inventoryReportDialog;
    private final SalesReportDialog salesReportDialog;
    private final UserManagementDialog userManagementDialog;
    private final CheckoutCartPanel checkoutCartPanel;
    private final ItemSearchPanel itemSearchPanel;
    private final CategoryManagementDialog categoryManagementDialog;

    private JTabbedPane tabbedPane;

    public void initializeUI() {
        log.info("Initializing main application frame");

        // Set FlatLaf theme
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            log.error("Failed to set FlatLaf theme", e);
        }

        // Load store configuration
        StoreConfigDTO config = configService.getStoreConfig();
        if (config != null) {
            setTitle(config.getWindowTitle() != null ? config.getWindowTitle() : config.getStoreName());

            // Load logo if available
            if (config.getLogoBlob() != null) {
                try {
                    ImageIcon logo = new ImageIcon(config.getLogoBlob());
                    setIconImage(logo.getImage());
                } catch (Exception e) {
                    log.error("Failed to load logo", e);
                }
            }
        } else {
            setTitle("POS System");
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Create menu bar
        setJMenuBar(createMenuBar());
        
        // Create toolbar
        JToolBar toolBar = createToolBar();
        add(toolBar, BorderLayout.NORTH);

        // Create main panel with tabs
        tabbedPane = new JTabbedPane();
        add(tabbedPane, BorderLayout.CENTER);

        // Add tabs based on user privileges
        addTabs();

        log.info("Main application frame initialized");
    }
    
    private JToolBar createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Category Management button
        if (SecurityContext.hasPrivilege("ITEM_REGISTER")) {
            JButton categoryBtn = new JButton("Manage Categories");
            categoryBtn.addActionListener(e -> openCategoryManagement());
            toolBar.add(categoryBtn);
            toolBar.addSeparator();
        }
        
        // Register Item button
        if (SecurityContext.hasPrivilege("ITEM_REGISTER")) {
            JButton registerBtn = new JButton("Register Item");
            registerBtn.addActionListener(e -> openItemRegistrationDialog());
            toolBar.add(registerBtn);
            toolBar.addSeparator();
        }
        
        // Restock button
        if (SecurityContext.hasPrivilege("ITEM_RESTOCK")) {
            JButton restockBtn = new JButton("Restock Item");
            restockBtn.addActionListener(e -> openRestockingDialog());
            toolBar.add(restockBtn);
            toolBar.addSeparator();
        }
        
        // Add some spacing
        toolBar.add(Box.createHorizontalGlue());
        
        // User info label
        if (SecurityContext.getCurrentUser() != null) {
            JLabel userLabel = new JLabel("User: " + SecurityContext.getCurrentUser().getUsername());
            toolBar.add(userLabel);
        }
        
        return toolBar;
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        // Items menu
        if (SecurityContext.hasPrivilege("ITEM_REGISTER")) {
            JMenu itemsMenu = new JMenu("Items");

            JMenuItem manageCategoriesItem = new JMenuItem("Manage Categories");
            manageCategoriesItem.addActionListener(e -> openCategoryManagement());
            itemsMenu.add(manageCategoriesItem);

            itemsMenu.addSeparator();

            JMenuItem registerItem = new JMenuItem("Register Item");
            registerItem.addActionListener(e -> openItemRegistrationDialog());
            itemsMenu.add(registerItem);

            menuBar.add(itemsMenu);
        }

        // Stock menu
        if (SecurityContext.hasPrivilege("ITEM_RESTOCK")) {
            JMenu stockMenu = new JMenu("Stock");
            JMenuItem restockItem = new JMenuItem("Restock Item");
            restockItem.addActionListener(e -> openRestockingDialog());
            stockMenu.add(restockItem);
            menuBar.add(stockMenu);
        }

        // Reports menu
        JMenu reportsMenu = new JMenu("Reports");
        JMenuItem inventoryReport = new JMenuItem("Inventory Report");
        inventoryReport.addActionListener(e -> openInventoryReport());
        reportsMenu.add(inventoryReport);

        JMenuItem salesReport = new JMenuItem("Sales Report");
        salesReport.addActionListener(e -> openSalesReport());
        reportsMenu.add(salesReport);
        menuBar.add(reportsMenu);

        // Users menu
        if (SecurityContext.hasPrivilege("MANAGE_USERS")) {
            JMenu usersMenu = new JMenu("Users");
            JMenuItem manageUsers = new JMenuItem("Manage Users");
            manageUsers.addActionListener(e -> openUserManagement());
            usersMenu.add(manageUsers);
            menuBar.add(usersMenu);
        }

        return menuBar;
    }

    private void addTabs() {
        // Initialize panels
        checkoutCartPanel.initialize();
        itemSearchPanel.initialize();

        // Checkout tab (always visible)
        if (SecurityContext.hasPrivilege("PROCESS_SALE")) {
            tabbedPane.addTab("Checkout", checkoutCartPanel);
        }

        // Inventory tab
        tabbedPane.addTab("Inventory", itemSearchPanel);
    }

    private void openItemRegistrationDialog() {
        log.info("Opening item registration dialog");
        itemRegistrationDialog.showDialog(this);
    }

    private void openCategoryManagement() {
        log.info("Opening category management");
        categoryManagementDialog.showDialog(this);
    }

    private void openRestockingDialog() {
        log.info("Opening restocking dialog");

        // First, let user select an item
        List<ItemDTO> items = itemService.getAllItems();
        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No items available. Please register items first.",
                    "No Items", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Create item selection dialog
        String[] itemNames = items.stream()
                .map(item -> item.getId() + " - " + item.getName())
                .toArray(String[]::new);

        String selected = (String) JOptionPane.showInputDialog(
                this,
                "Select an item to restock:",
                "Select Item",
                JOptionPane.QUESTION_MESSAGE,
                null,
                itemNames,
                itemNames[0]);

        if (selected != null) {
            // Extract item ID from selection
            Long itemId = Long.parseLong(selected.split(" - ")[0]);
            restockingDialog.showDialog(this, itemId);
        }
    }

    private void openInventoryReport() {
        log.info("Opening inventory report");
        inventoryReportDialog.showDialog(this);
    }

    private void openSalesReport() {
        log.info("Opening sales report");
        salesReportDialog.showDialog(this);
    }

    private void openUserManagement() {
        log.info("Opening user management");
        userManagementDialog.showDialog(this);
    }

    public void display() {
        setVisible(true);
    }
}
