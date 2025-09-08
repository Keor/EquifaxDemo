package com.example.api.EquifaxDemo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AuditService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void log(String actor, String action, String entity, String entityId, Map<String, Object> details) {
        try {
            String json = objectMapper.valueToTree(details).toString();
            jdbcTemplate.update(
                    "INSERT INTO audit_log(actor, action, entity, entity_id, details) VALUES (?,?,?,?,to_json(?::json))",
                    actor, action, entity, entityId, json
            );
        } catch (Exception e) {
            log.warn("Fallo registrando auditoría: {}", e.getMessage());
        }
    }
}


