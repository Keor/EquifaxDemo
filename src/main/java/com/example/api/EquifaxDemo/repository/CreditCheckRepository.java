package com.example.api.EquifaxDemo.repository;

import com.example.api.EquifaxDemo.model.CreditCheck;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CreditCheckRepository extends JpaRepository<CreditCheck, UUID> {
}


