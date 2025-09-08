package com.example.api.EquifaxDemo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class DotenvEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(DotenvEnvironmentPostProcessor.class);
    private static final String PROPERTY_SOURCE_NAME = "dotenvPropertySource";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Map<String, Object> dotenvEntries = loadDotenv();
        if (dotenvEntries.isEmpty()) {
            return;
        }

        environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, dotenvEntries));

        dotenvEntries.forEach((key, value) -> {
            if (value != null) {
                System.setProperty(key, String.valueOf(value));
            }
        });

        if (dotenvEntries.containsKey("SUPABASE_JDBC")) {
            logger.info(".env loaded: SUPABASE_JDBC available in Environment");
        } else {
            logger.debug(".env loaded with {} entries", dotenvEntries.size());
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    private Map<String, Object> loadDotenv() {
        Map<String, Object> map = new HashMap<>();

        File cwdEnv = new File(System.getProperty("user.dir"), ".env");
        if (cwdEnv.isFile()) {
            try {
                parseIntoMap(Files.newBufferedReader(cwdEnv.toPath(), StandardCharsets.UTF_8), map);
                return map;
            } catch (IOException e) {
                logger.warn("Failed reading {}: {}", cwdEnv.getAbsolutePath(), e.getMessage());
            }
        }

        try (InputStream in = getClass().getResourceAsStream("/.env")) {
            if (in != null) {
                parseIntoMap(new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)), map);
            }
        } catch (IOException e) {
            logger.warn("Failed reading classpath .env: {}", e.getMessage());
        }

        return map;
    }

    private void parseIntoMap(BufferedReader reader, Map<String, Object> map) throws IOException {
        String rawLine;
        while ((rawLine = reader.readLine()) != null) {
            String line = rawLine;
            // Remove potential UTF-8 BOM from first line
            if (!line.isEmpty() && line.charAt(0) == '\uFEFF') {
                line = line.substring(1);
            }
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int idx = line.indexOf('=');
            if (idx <= 0) {
                continue;
            }
            String key = line.substring(0, idx).trim();
            if (!key.isEmpty() && key.charAt(0) == '\uFEFF') {
                key = key.substring(1);
            }
            String value = line.substring(idx + 1).trim();
            if ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'"))) {
                value = value.substring(1, value.length() - 1);
            }
            if (!key.isEmpty()) {
                map.put(key, value);
            }
        }
    }
}


