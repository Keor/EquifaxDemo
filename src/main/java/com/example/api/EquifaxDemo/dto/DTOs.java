package com.example.api.EquifaxDemo.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class DTOs {
    private DTOs() {}

    public record CreateApplicantDTO(
            @NotBlank String rut,
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotNull @DecimalMin("0") BigDecimal monthlyIncome
    ) {}

    public record CreateConsentDTO(
            @NotNull UUID applicantId,
            @NotNull @FutureOrPresent Instant expiresAt,
            @NotBlank String scope
    ) {}

    public record CreateCreditCheckDTO(
            @NotNull UUID applicantId
    ) {}

    public record CreditCheckResponseDTO(
            UUID id, String band, Integer score, String decision, String providerRef, List<String> reasons
    ) {}
}


