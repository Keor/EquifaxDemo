package com.example.api.EquifaxDemo.controller;

import com.example.api.EquifaxDemo.dto.DTOs.CreateCreditCheckDTO;
import com.example.api.EquifaxDemo.dto.DTOs.CreditCheckResponseDTO;
import com.example.api.EquifaxDemo.model.CreditCheck;
import com.example.api.EquifaxDemo.repository.CreditCheckRepository;
import com.example.api.EquifaxDemo.service.CreditCheckService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/credit-checks")
public class CreditCheckController {

    private final CreditCheckService service;
    private final CreditCheckRepository repo;

    public CreditCheckController(CreditCheckService service, CreditCheckRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @PostMapping
    public ResponseEntity<CreditCheckResponseDTO> create(@Valid @RequestBody CreateCreditCheckDTO dto,
                                                         @RequestHeader(value = "X-Actor", defaultValue = "SYSTEM") String actor) {
        CreditCheck cc = service.createCheck(dto.applicantId(), actor);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CreditCheckResponseDTO(
                        cc.getId(), cc.getBand(), cc.getScore(), cc.getDecision(), cc.getProviderRef(),
                        cc.getReasonCodes() == null ? List.of() : List.of(cc.getReasonCodes().split(";"))
                ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CreditCheckResponseDTO> get(@PathVariable UUID id) {
        CreditCheck cc = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok(new CreditCheckResponseDTO(
                cc.getId(), cc.getBand(), cc.getScore(), cc.getDecision(), cc.getProviderRef(),
                cc.getReasonCodes() == null ? List.of() : List.of(cc.getReasonCodes().split(";"))
        ));
    }
}


