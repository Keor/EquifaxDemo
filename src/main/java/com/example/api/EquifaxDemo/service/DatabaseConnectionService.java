package com.example.api.EquifaxDemo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class DatabaseConnectionService {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConnectionService.class);

    private final DataSource dataSource;

    public DatabaseConnectionService(DataSource dataSource) {
        this.dataSource = dataSource; // Singleton por defecto en Spring
    }

    public boolean ensureConnectionWithRetry(int maxAttempts, long sleepMillis) {
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try (Connection ignored = dataSource.getConnection()) {
                if (attempt > 1) {
                    log.info("Conexión a DB establecida en reintento {}", attempt);
                } else {
                    log.info("Conexión a DB establecida");
                }
                return true;
            } catch (SQLException ex) {
                log.warn("Fallo de conexión a DB (intento {}/{}): {}", attempt, maxAttempts, ex.getMessage());
                if (attempt == maxAttempts) {
                    log.error("No se pudo establecer conexión a DB tras {} intentos", maxAttempts);
                    return false;
                }
                try {
                    Thread.sleep(sleepMillis);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
        }
        return false;
    }
}


