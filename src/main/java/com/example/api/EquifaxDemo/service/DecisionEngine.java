package com.example.api.EquifaxDemo.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DecisionEngine {

    public String band(int score) {
        if (score >= 800) return "A";
        if (score >= 650) return "B";
        if (score >= 500) return "C";
        return "D";
    }

    public String decide(int score, BigDecimal monthlyIncome) {
        if (score >= 800 && monthlyIncome.compareTo(new BigDecimal("1200000")) >= 0) return "APPROVE";
        if (score >= 650 && monthlyIncome.compareTo(new BigDecimal("700000")) >= 0)  return "APPROVE";
        if (score >= 500) return "REVIEW";
        return "DECLINE";
    }
}


