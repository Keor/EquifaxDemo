package com.example.api.EquifaxDemo.repository;

import com.example.api.EquifaxDemo.model.Consent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ConsentRepository extends JpaRepository<Consent, UUID> {

    @Query("""
    select c from Consent c
    where c.applicant.id = :applicantId
      and c.scope = :scope
      and :instant >= c.grantedAt and :instant < c.expiresAt
    order by c.expiresAt desc
    """)
    List<Consent> findActive(@Param("applicantId") UUID applicantId,
                              @Param("scope") String scope,
                              @Param("instant") Instant instant);
}


