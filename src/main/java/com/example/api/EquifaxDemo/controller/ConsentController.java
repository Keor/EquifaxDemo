package com.example.api.EquifaxDemo.controller;

import com.example.api.EquifaxDemo.dto.DTOs.CreateConsentDTO;
import com.example.api.EquifaxDemo.model.Consent;
import com.example.api.EquifaxDemo.repository.ApplicantRepository;
import com.example.api.EquifaxDemo.repository.ConsentRepository;
import com.example.api.EquifaxDemo.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/consents")
public class ConsentController {

    private final ApplicantRepository applicantRepo;
    private final ConsentRepository consentRepo;
    private final AuditService audit;

    public ConsentController(ApplicantRepository applicantRepo, ConsentRepository consentRepo, AuditService audit) {
        this.applicantRepo = applicantRepo;
        this.consentRepo = consentRepo;
        this.audit = audit;
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateConsentDTO dto,
                                    @RequestHeader(value = "X-Actor", defaultValue = "SYSTEM") String actor) {
        var applicant = applicantRepo.findById(dto.applicantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Applicant not found"));

        Consent c = new Consent();
        c.setApplicant(applicant);
        c.setGrantedAt(java.time.Instant.now());
        c.setExpiresAt(dto.expiresAt());
        c.setScope(dto.scope());
        var saved = consentRepo.save(c);

        audit.log(actor, "CREATE_CONSENT", "consent", saved.getId().toString(),
                Map.of("applicantId", applicant.getId().toString(), "scope", c.getScope()));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", saved.getId()));
    }
}


