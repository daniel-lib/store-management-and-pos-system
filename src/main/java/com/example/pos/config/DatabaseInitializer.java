package com.example.pos.config;

import com.example.pos.entity.Privilege;
import com.example.pos.entity.Role;
import com.example.pos.repository.PrivilegeRepository;
import com.example.pos.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializer {
    private final PrivilegeRepository privilegeRepository;
    private final RoleRepository roleRepository;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void initializeDatabase() {
        log.info("Initializing database with default data");
        
        try {
            // Small delay to ensure database is fully ready
            Thread.sleep(500);
            
            // Create privileges if they don't exist
            Privilege itemRegister = createPrivilegeIfNotExists("ITEM_REGISTER");
            Privilege itemRestock = createPrivilegeIfNotExists("ITEM_RESTOCK");
            Privilege processSale = createPrivilegeIfNotExists("PROCESS_SALE");
            Privilege manageUsers = createPrivilegeIfNotExists("MANAGE_USERS");
            
            // Create OWNER role with all privileges
            if (!roleRepository.existsByRoleName("OWNER")) {
                log.info("Creating OWNER role");
                Role ownerRole = new Role();
                ownerRole.setRoleName("OWNER");
                Set<Privilege> ownerPrivileges = new HashSet<>();
                ownerPrivileges.add(itemRegister);
                ownerPrivileges.add(itemRestock);
                ownerPrivileges.add(processSale);
                ownerPrivileges.add(manageUsers);
                ownerRole.setPrivileges(ownerPrivileges);
                roleRepository.save(ownerRole);
                log.info("OWNER role created");
            }
            
            // Create CASHIER role with limited privileges
            if (!roleRepository.existsByRoleName("CASHIER")) {
                log.info("Creating CASHIER role");
                Role cashierRole = new Role();
                cashierRole.setRoleName("CASHIER");
                Set<Privilege> cashierPrivileges = new HashSet<>();
                cashierPrivileges.add(itemRegister);
                cashierPrivileges.add(itemRestock);
                cashierPrivileges.add(processSale);
                cashierRole.setPrivileges(cashierPrivileges);
                roleRepository.save(cashierRole);
                log.info("CASHIER role created");
            }
            
            log.info("Database initialization completed");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Database initialization interrupted", e);
        } catch (Exception e) {
            log.error("Error during database initialization", e);
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    private Privilege createPrivilegeIfNotExists(String privilegeName) {
        return privilegeRepository.findByPrivilegeName(privilegeName)
            .orElseGet(() -> {
                log.info("Creating privilege: {}", privilegeName);
                Privilege privilege = new Privilege();
                privilege.setPrivilegeName(privilegeName);
                return privilegeRepository.save(privilege);
            });
    }
}
