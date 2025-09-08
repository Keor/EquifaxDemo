package com.example.api.EquifaxDemo.repository;

import com.example.api.EquifaxDemo.model.Applicant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ApplicantRepository extends JpaRepository<Applicant, UUID> {
    Optional<Applicant> findByRut(String rut);
}


