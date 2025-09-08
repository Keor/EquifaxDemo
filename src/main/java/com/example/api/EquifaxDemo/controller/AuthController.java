package com.example.api.EquifaxDemo.controller;

import com.example.api.EquifaxDemo.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtService jwtService;

    public AuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @PostMapping("/token")
    public ResponseEntity<?> token(@RequestHeader(value = "X-Api-Key", required = false) String apiKey) {
        // Demo: emitir JWT si API key coincide; en real, validar credenciales
        if (apiKey == null || !apiKey.equals("super-secret")) {
            return ResponseEntity.status(401).body(Map.of("error", "invalid_api_key"));
        }
        String jwt = jwtService.generateToken("demo-user", Map.of("role", "API"));
        long expiresIn = jwtService.getExpiresInSeconds();
        return ResponseEntity.ok(Map.of("access_token", jwt, "token_type", "Bearer", "expires_in", expiresIn));
    }
}


