package com.utopios.bank.transactions;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@SpringBootApplication
public class TransactionsApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(TransactionsApiApplication.class, args);
    }
}

@Entity
@Table(name = "transactions")
class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String transactionId;
    private String fromIban;
    private String toIban;
    private String toName;
    private BigDecimal amount;
    private String currency;
    private String type; // TRANSFER, PAYMENT, DIRECT_DEBIT, CARD, FEE, SALARY
    private String status; // PENDING, COMPLETED, REJECTED, CANCELLED
    private String description;
    private String category; // FOOD, TRANSPORT, UTILITIES, SALARY, TRANSFER, etc.
    private LocalDateTime executedAt;
    private String reference;

    public Transaction() {}

    public Transaction(String transactionId, String fromIban, String toIban, String toName,
                      BigDecimal amount, String currency, String type, String status,
                      String description, String category, LocalDateTime executedAt) {
        this.transactionId = transactionId;
        this.fromIban = fromIban;
        this.toIban = toIban;
        this.toName = toName;
        this.amount = amount;
        this.currency = currency;
        this.type = type;
        this.status = status;
        this.description = description;
        this.category = category;
        this.executedAt = executedAt;
        this.reference = "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public Long getId() { return id; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getFromIban() { return fromIban; }
    public void setFromIban(String fromIban) { this.fromIban = fromIban; }
    public String getToIban() { return toIban; }
    public void setToIban(String toIban) { this.toIban = toIban; }
    public String getToName() { return toName; }
    public void setToName(String toName) { this.toName = toName; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public LocalDateTime getExecutedAt() { return executedAt; }
    public void setExecutedAt(LocalDateTime executedAt) { this.executedAt = executedAt; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
}

interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByFromIbanOrToIbanOrderByExecutedAtDesc(String fromIban, String toIban);
    Optional<Transaction> findByTransactionId(String transactionId);
    List<Transaction> findByFromIbanAndExecutedAtBetween(String fromIban, LocalDateTime start, LocalDateTime end);
}

@Service
class TransactionService {
    final TransactionRepository repo;

    public TransactionService(TransactionRepository repo) {
        this.repo = repo;
    }

    public List<Transaction> findByIban(String iban, int limit) {
        List<Transaction> all = repo.findByFromIbanOrToIbanOrderByExecutedAtDesc(iban, iban);
        return all.stream().limit(limit).toList();
    }

    public Transaction initiateTransfer(TransferRequest req) {
        String txId = "TX-" + String.format("%06d", (int)(Math.random() * 999999));
        Transaction tx = new Transaction(
            txId, req.fromIban, req.toIban, req.toName,
            req.amount, req.currency != null ? req.currency : "EUR",
            "TRANSFER", "PENDING", req.description, "TRANSFER",
            LocalDateTime.now()
        );
        return repo.save(tx);
    }

    public void seedData() {
        if (repo.count() > 0) return;
        LocalDateTime now = LocalDateTime.now();
        
        // Marie Dupont - CUST-001 / FR7630006000011234567890189
        repo.save(new Transaction("TX-100001", "FR7630006000011234567890189", "FR7610011000201987654321098",
                "EDF Électricité", new BigDecimal("-89.50"), "EUR", "DIRECT_DEBIT", "COMPLETED",
                "Facture électricité mars", "UTILITIES", now.minusDays(45)));
        repo.save(new Transaction("TX-100002", "FR7630006000011234567890189", "FR7630004000010000987654321",
                "Carrefour Hypermarché", new BigDecimal("-124.67"), "EUR", "CARD", "COMPLETED",
                "Courses alimentaires", "FOOD", now.minusDays(30)));
        repo.save(new Transaction("TX-100003", "FR7655555555551234567890123", "FR7630006000011234567890189",
                "UTOPIOS CORP SA", new BigDecimal("2850.00"), "EUR", "SALARY", "COMPLETED",
                "Salaire Mars 2026", "SALARY", now.minusDays(28)));
        repo.save(new Transaction("TX-100004", "FR7630006000011234567890189", "FR7630006000011234567890289",
                "Compte épargne", new BigDecimal("-500.00"), "EUR", "TRANSFER", "COMPLETED",
                "Épargne mensuelle", "TRANSFER", now.minusDays(25)));
        repo.save(new Transaction("TX-100005", "FR7630006000011234567890189", "FR7611111111111111111111111",
                "Netflix SAS", new BigDecimal("-13.49"), "EUR", "DIRECT_DEBIT", "COMPLETED",
                "Abonnement streaming", "SUBSCRIPTION", now.minusDays(15)));
        repo.save(new Transaction("TX-100006", "FR7630006000011234567890189", "FR7622222222222222222222222",
                "Dr. Leblanc", new BigDecimal("-50.00"), "EUR", "CARD", "COMPLETED",
                "Consultation médecin", "HEALTH", now.minusDays(10)));
        repo.save(new Transaction("TX-100007", "FR7630006000011234567890189", "FR7633333333333333333333333",
                "Total Énergies", new BigDecimal("-65.30"), "EUR", "CARD", "COMPLETED",
                "Essence voiture", "TRANSPORT", now.minusDays(5)));
        repo.save(new Transaction("TX-100008", "FR7630006000011234567890189", "FR7644444444444444444444444",
                "Location vacances Airbnb", new BigDecimal("-780.00"), "EUR", "CARD", "PENDING",
                "Réservation Biarritz", "TRAVEL", now.minusDays(1)));
        
        // Jean Martin - CUST-002
        repo.save(new Transaction("TX-200001", "FR7655555555551234567890123", "FR7612345678901234567890123",
                "UTOPIOS CORP SA", new BigDecimal("2100.00"), "EUR", "SALARY", "COMPLETED",
                "Salaire Mars", "SALARY", now.minusDays(28)));
        repo.save(new Transaction("TX-200002", "FR7612345678901234567890123", "FR7688888888888888888888888",
                "SFR Mobile", new BigDecimal("-39.90"), "EUR", "DIRECT_DEBIT", "COMPLETED",
                "Forfait mobile", "UTILITIES", now.minusDays(5)));
        repo.save(new Transaction("TX-200003", "FR7612345678901234567890123", "FR7611111111111111111111111",
                "Uber Eats", new BigDecimal("-23.50"), "EUR", "CARD", "COMPLETED",
                "Commande restaurant", "FOOD", now.minusDays(2)));
        
        // Sophie Bernard VIP - CUST-003
        repo.save(new Transaction("TX-300001", "FR7655555555551234567890123", "FR7630003000003456789012391",
                "HEXAGONE CONSEIL SAS", new BigDecimal("6500.00"), "EUR", "SALARY", "COMPLETED",
                "Salaire Mars - Dirigeant", "SALARY", now.minusDays(28)));
        repo.save(new Transaction("TX-300002", "FR7630003000003456789012391", "FR7699999999999999999999999",
                "BNP Paribas Immobilier", new BigDecimal("-1850.00"), "EUR", "DIRECT_DEBIT", "COMPLETED",
                "Mensualité prêt immobilier", "LOAN", now.minusDays(5)));
        repo.save(new Transaction("TX-300003", "FR7630003000003456789012391", "FR7655555566667777888899990",
                "Le Relais Saint-Germain", new BigDecimal("-420.00"), "EUR", "CARD", "COMPLETED",
                "Dîner client", "BUSINESS", now.minusDays(3)));
        
        // Ahmed Benali - CUST-004
        repo.save(new Transaction("TX-400001", "FR7620041000018765432109876", "FR7611223344556677889900112",
                "AMAZON EU SARL", new BigDecimal("-89.99"), "EUR", "CARD", "COMPLETED",
                "Achat en ligne électronique", "SHOPPING", now.minusDays(7)));
        repo.save(new Transaction("TX-400002", "FR7620041000018765432109876", "FR7633334455667788990011223",
                "RATP", new BigDecimal("-84.10"), "EUR", "CARD", "COMPLETED",
                "Pass Navigo mensuel", "TRANSPORT", now.minusDays(20)));
    }
}

class TransferRequest {
    public String fromIban;
    public String toIban;
    public String toName;
    public BigDecimal amount;
    public String currency;
    public String description;
}

@RestController
@RequestMapping("/transactions")
class TransactionController {
    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
        this.service.seedData();
    }

    @GetMapping
    public List<Transaction> listTransactions(
            @RequestParam(required = false) String iban,
            @RequestParam(required = false, defaultValue = "50") int limit) {
        if (iban != null) {
            return service.findByIban(iban, limit);
        }
        return Collections.emptyList();
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<Transaction> getTransaction(@PathVariable String transactionId) {
        return service.repo.findByTransactionId(transactionId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/transfers")
    public ResponseEntity<Map<String, Object>> initiateTransfer(@RequestBody TransferRequest req) {
        if (req.fromIban == null || req.toIban == null || req.amount == null) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "BAD_REQUEST",
                "message", "fromIban, toIban, amount are required"
            ));
        }
        
        Transaction tx = service.initiateTransfer(req);
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("transactionId", tx.getTransactionId());
        response.put("reference", tx.getReference());
        response.put("status", "ACCEPTED_FOR_PROCESSING");
        response.put("fromIban", tx.getFromIban());
        response.put("toIban", tx.getToIban());
        response.put("amount", tx.getAmount());
        response.put("currency", tx.getCurrency());
        response.put("estimatedCompletionDate", LocalDateTime.now().plusDays(2)
                .format(DateTimeFormatter.ISO_LOCAL_DATE));
        response.put("_demo_notice", "Virement SIMULÉ - démo pédagogique uniquement");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "status", "UP",
            "service", "transactions-api",
            "version", "1.0.0",
            "transactionsTotal", service.repo.count()
        );
    }
}
