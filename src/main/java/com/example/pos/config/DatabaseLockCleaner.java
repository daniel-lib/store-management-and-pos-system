package com.example.pos.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
@Slf4j
public class DatabaseLockCleaner {

    @PostConstruct
    public void cleanDatabaseLocks() {
        try {
            // Clean up SQLite lock files
            String[] lockFiles = {
                "pos_system.db-shm",
                "pos_system.db-wal",
                "pos_system.db-journal"
            };
            
            for (String lockFile : lockFiles) {
                Path lockPath = Paths.get(lockFile);
                if (Files.exists(lockPath)) {
                    try {
                        Files.delete(lockPath);
                        log.info("Deleted lock file: {}", lockFile);
                    } catch (Exception e) {
                        log.warn("Could not delete lock file {}: {}", lockFile, e.getMessage());
                    }
                }
            }
            
            log.info("Database lock cleanup completed");
        } catch (Exception e) {
            log.error("Error during database lock cleanup", e);
        }
    }
}
