package com.example.api.EquifaxDemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class EquifaxDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(EquifaxDemoApplication.class, args);
	}

    @Bean
    ApplicationRunner logEnvOnStartup() {
        Logger log = LoggerFactory.getLogger(EquifaxDemoApplication.class);
        return args -> {
            String jdbc = System.getProperty("SUPABASE_JDBC", System.getenv("SUPABASE_JDBC"));
            if (jdbc == null || jdbc.isBlank()) {
                log.warn("SUPABASE_JDBC no está definido");
            } else {
                String masked = jdbc.replaceAll("(?i)(password=)([^&]+)", "$1****");
                log.info("SUPABASE_JDBC detectado: {}", masked);
            }
        };
    }
}
