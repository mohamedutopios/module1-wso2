package com.utopios.bank.creditscoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@SpringBootApplication
public class CreditScoringApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(CreditScoringApiApplication.class, args);
    }
}

@RestController
@RequestMapping("/credit-scoring")
class CreditScoringController {

    // Base de scores pré-calculés (simulation d'un moteur ML)
    private final Map<String, Integer> customerScores = Map.of(
        "CUST-001", 742,  // Marie - excellent
        "CUST-002", 630,  // Jean - bon mais jeune
        "CUST-003", 810,  // Sophie - VIP PEP
        "CUST-004", 685,  // Ahmed - bon
        "CUST-005", 420,  // Carla - risqué (KYC expiré)
        "CUST-006", 795   // Thomas - premium
    );

    @GetMapping("/score/{customerId}")
    public ResponseEntity<Map<String, Object>> getScore(@PathVariable String customerId) {
        Integer score = customerScores.get(customerId);
        if (score == null) {
            return ResponseEntity.notFound().build();
        }

        String rating = getRating(score);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("customerId", customerId);
        response.put("score", score);
        response.put("maxScore", 850);
        response.put("rating", rating);
        response.put("ratingLabel", getRatingLabel(rating));
        response.put("riskLevel", getRiskLevel(score));
        response.put("calculatedAt", LocalDateTime.now().toString());
        response.put("validUntil", LocalDate.now().plusMonths(3).toString());
        response.put("factors", getFactors(customerId, score));
        response.put("recommendations", getRecommendations(score));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/evaluate")
    public ResponseEntity<Map<String, Object>> evaluateLoanApplication(
            @RequestBody Map<String, Object> loanRequest) {
        
        String customerId = (String) loanRequest.get("customerId");
        Number amountNum = (Number) loanRequest.get("requestedAmount");
        Integer termMonths = (Integer) loanRequest.get("termMonths");
        String purpose = (String) loanRequest.get("purpose");
        
        if (customerId == null || amountNum == null || termMonths == null) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "customerId, requestedAmount, termMonths are required"
            ));
        }
        
        BigDecimal amount = BigDecimal.valueOf(amountNum.doubleValue());
        Integer score = customerScores.get(customerId);
        
        Map<String, Object> decision = new LinkedHashMap<>();
        decision.put("applicationId", "APP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        decision.put("customerId", customerId);
        decision.put("requestedAmount", amount);
        decision.put("termMonths", termMonths);
        decision.put("purpose", purpose);
        
        if (score == null) {
            decision.put("decision", "REJECTED");
            decision.put("reason", "Customer not found in scoring database");
            return ResponseEntity.ok(decision);
        }
        
        decision.put("customerScore", score);
        
        // Règles métier simples de décision
        if (score >= 750) {
            decision.put("decision", "APPROVED");
            decision.put("approvedAmount", amount);
            decision.put("interestRate", "3.2%");
            decision.put("monthlyPayment", computeMonthly(amount, 3.2, termMonths));
        } else if (score >= 650) {
            BigDecimal maxAmount = new BigDecimal("50000");
            BigDecimal approvedAmount = amount.min(maxAmount);
            decision.put("decision", "APPROVED");
            decision.put("approvedAmount", approvedAmount);
            decision.put("interestRate", "4.8%");
            decision.put("monthlyPayment", computeMonthly(approvedAmount, 4.8, termMonths));
            if (amount.compareTo(maxAmount) > 0) {
                decision.put("note", "Montant réduit selon politique de risque");
            }
        } else if (score >= 550) {
            decision.put("decision", "APPROVED_WITH_GUARANTEES");
            decision.put("approvedAmount", amount.min(new BigDecimal("15000")));
            decision.put("interestRate", "7.5%");
            decision.put("requiredGuarantees", List.of(
                "Caution solidaire d'un tiers",
                "Justificatifs revenus 6 derniers mois"
            ));
        } else {
            decision.put("decision", "REJECTED");
            decision.put("reason", "Score de crédit insuffisant");
            decision.put("reapplyAfter", LocalDate.now().plusMonths(6).toString());
        }
        
        decision.put("evaluatedAt", LocalDateTime.now().toString());
        decision.put("_demo_notice", "Décision SIMULÉE - démo pédagogique");
        return ResponseEntity.ok(decision);
    }

    private BigDecimal computeMonthly(BigDecimal amount, double annualRate, int months) {
        double r = annualRate / 100 / 12;
        double monthly = amount.doubleValue() * r / (1 - Math.pow(1 + r, -months));
        return new BigDecimal(monthly).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private String getRating(int score) {
        if (score >= 800) return "AAA";
        if (score >= 750) return "AA";
        if (score >= 700) return "A";
        if (score >= 650) return "BBB";
        if (score >= 600) return "BB";
        if (score >= 550) return "B";
        return "C";
    }

    private String getRatingLabel(String rating) {
        return switch (rating) {
            case "AAA" -> "Exceptionnel";
            case "AA" -> "Très bon";
            case "A" -> "Bon";
            case "BBB" -> "Acceptable";
            case "BB" -> "Moyen";
            case "B" -> "Faible";
            default -> "Risque élevé";
        };
    }

    private String getRiskLevel(int score) {
        if (score >= 700) return "LOW";
        if (score >= 600) return "MEDIUM";
        return "HIGH";
    }

    private List<Map<String, Object>> getFactors(String customerId, int score) {
        List<Map<String, Object>> factors = new ArrayList<>();
        factors.add(Map.of("factor", "Historique de paiement", "impact", "+", "weight", 35));
        factors.add(Map.of("factor", "Utilisation du crédit", "impact", score > 650 ? "+" : "-", "weight", 30));
        factors.add(Map.of("factor", "Ancienneté client", "impact", "+", "weight", 15));
        factors.add(Map.of("factor", "Diversité des produits", "impact", "+", "weight", 10));
        factors.add(Map.of("factor", "Demandes récentes", "impact", score < 600 ? "-" : "neutral", "weight", 10));
        return factors;
    }

    private List<String> getRecommendations(int score) {
        if (score >= 750) return List.of("Éligible à tous produits");
        if (score >= 650) return List.of("Éligible crédit conso standard", "Envisager consolidation");
        if (score >= 550) return List.of("Renforcer l'épargne 6 mois", "Réduire utilisation crédit renouvelable");
        return List.of("Consultation conseiller recommandée", "Plan de redressement personnel à envisager");
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "status", "UP",
            "service", "credit-scoring-api",
            "version", "1.0.0",
            "scoredCustomers", customerScores.size()
        );
    }
}
