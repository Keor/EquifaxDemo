package com.example.api.EquifaxDemo.controller;

import com.example.api.EquifaxDemo.dto.DTOs.CreateApplicantDTO;
import com.example.api.EquifaxDemo.model.Applicant;
import com.example.api.EquifaxDemo.repository.ApplicantRepository;
import com.example.api.EquifaxDemo.util.RutUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/applicants")
public class ApplicantController {

    private final ApplicantRepository repo;

    public ApplicantController(ApplicantRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateApplicantDTO dto) {
        String normalized = RutUtils.normalizeRut(dto.rut());
        if (repo.findByRut(normalized).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "RUT already exists", "rut", normalized));
        }
        Applicant a = new Applicant();
        a.setRut(normalized);
        a.setFirstName(dto.firstName());
        a.setLastName(dto.lastName());
        a.setMonthlyIncome(dto.monthlyIncome());
        Applicant saved = repo.save(a);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", saved.getId()));
    }
}


