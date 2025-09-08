package com.example.api.EquifaxDemo.service;

import com.example.api.EquifaxDemo.model.Applicant;
import com.example.api.EquifaxDemo.model.Consent;
import com.example.api.EquifaxDemo.model.CreditCheck;
import com.example.api.EquifaxDemo.repository.ApplicantRepository;
import com.example.api.EquifaxDemo.repository.ConsentRepository;
import com.example.api.EquifaxDemo.repository.CreditCheckRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class CreditCheckService {

    private static final Logger log = LoggerFactory.getLogger(CreditCheckService.class);

    private final ApplicantRepository applicantRepository;
    private final ConsentRepository consentRepository;
    private final CreditCheckRepository creditCheckRepository;
    private final DecisionEngine decisionEngine;
    private final AuditService auditService;
    private final DatabaseConnectionService dbChecker;

    public CreditCheckService(ApplicantRepository applicantRepository,
                              ConsentRepository consentRepository,
                              CreditCheckRepository creditCheckRepository,
                              DecisionEngine decisionEngine,
                              AuditService auditService,
                              DatabaseConnectionService dbChecker) {
        this.applicantRepository = applicantRepository;
        this.consentRepository = consentRepository;
        this.creditCheckRepository = creditCheckRepository;
        this.decisionEngine = decisionEngine;
        this.auditService = auditService;
        this.dbChecker = dbChecker;
    }

    @Transactional
    public CreditCheck createCheck(UUID applicantId, String actor) {
        log.debug("Iniciando evaluación de crédito para applicant {}", applicantId);

        // Verificar conexión con reintentos breves
        if (!dbChecker.ensureConnectionWithRetry(3, 1000)) {
            throw new IllegalStateException("No hay conexión a la base de datos");
        }

        Applicant applicant = applicantRepository.findById(applicantId)
                .orElseThrow(() -> new IllegalArgumentException("Applicant not found"));

        Instant now = Instant.now();
        List<Consent> consents = consentRepository.findActive(applicantId, "CREDIT_SCORE", now);
        if (consents.isEmpty()) {
            log.info("Sin consentimiento activo para applicant {}", applicantId);
            throw new IllegalStateException("No active consent for CREDIT_SCORE");
        }
        Consent consent = consents.getFirst();

        // Calcular "score" determinístico simple a partir del RUT
        int base = Math.abs(applicant.getRut().hashCode() % 700) + 200; // 200..899
        int score = Math.max(300, Math.min(950, base));
        String band = decisionEngine.band(score);
        String decision = decisionEngine.decide(score, applicant.getMonthlyIncome());

        CreditCheck check = new CreditCheck();
        check.setApplicant(applicant);
        check.setConsent(consent);
        check.setScore(score);
        check.setBand(band);
        check.setDecision(decision);
        check.setProviderRef("EQX-DEMO-" + UUID.randomUUID());
        check.setReasonCodes(bandReason(band));
        CreditCheck saved = creditCheckRepository.save(check);

        auditService.log(actor, "GET_SCORE", "credit_check", saved.getId().toString(),
                Map.of("applicantId", applicant.getId().toString(), "band", band, "decision", decision));

        return saved;
    }

    public Optional<CreditCheck> findById(UUID id) {
        return creditCheckRepository.findById(id);
    }

    private String bandReason(String band) {
        return switch (band) {
            case "A" -> "EXCELLENT_HISTORY";
            case "B" -> "MEDIUM_RISK";
            case "C" -> "REVIEW";
            default -> "HIGH_RISK";
        };
    }
}


