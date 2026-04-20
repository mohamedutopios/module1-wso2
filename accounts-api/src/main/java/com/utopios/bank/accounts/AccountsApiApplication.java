package com.utopios.bank.accounts;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@SpringBootApplication
public class AccountsApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(AccountsApiApplication.class, args);
    }
}

// ================================================================
// ENTITY
// ================================================================
@Entity
@Table(name = "accounts")
class Account {
    @Id
    private String iban;
    private String customerId;
    private String holderName;
    private String accountType; // CHECKING, SAVINGS, CREDIT
    private BigDecimal balance;
    private String currency;
    private String status; // ACTIVE, BLOCKED, CLOSED
    private LocalDateTime openedAt;
    private BigDecimal overdraftLimit;

    public Account() {}

    public Account(String iban, String customerId, String holderName, String accountType,
                   BigDecimal balance, String currency, String status, BigDecimal overdraftLimit) {
        this.iban = iban;
        this.customerId = customerId;
        this.holderName = holderName;
        this.accountType = accountType;
        this.balance = balance;
        this.currency = currency;
        this.status = status;
        this.openedAt = LocalDateTime.now().minusYears(2);
        this.overdraftLimit = overdraftLimit;
    }

    public String getIban() { return iban; }
    public void setIban(String iban) { this.iban = iban; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getOpenedAt() { return openedAt; }
    public void setOpenedAt(LocalDateTime openedAt) { this.openedAt = openedAt; }
    public BigDecimal getOverdraftLimit() { return overdraftLimit; }
    public void setOverdraftLimit(BigDecimal overdraftLimit) { this.overdraftLimit = overdraftLimit; }
}

// ================================================================
// REPOSITORY
// ================================================================
interface AccountRepository extends JpaRepository<Account, String> {
    List<Account> findByCustomerId(String customerId);
    List<Account> findByStatus(String status);
    
    @Query("SELECT a FROM Account a WHERE a.balance >= :minBalance")
    List<Account> findHighBalanceAccounts(BigDecimal minBalance);
}

// ================================================================
// SERVICE
// ================================================================
@Service
class AccountService {
    final AccountRepository repo;

    public AccountService(AccountRepository repo) {
        this.repo = repo;
    }

    public List<Account> findAll(String customerId) {
        if (customerId != null && !customerId.isEmpty()) {
            return repo.findByCustomerId(customerId);
        }
        return repo.findAll();
    }

    public Optional<Account> findByIban(String iban) {
        return repo.findById(iban);
    }

    public Account updateBalance(String iban, BigDecimal newBalance) {
        Account a = repo.findById(iban).orElseThrow();
        a.setBalance(newBalance);
        return repo.save(a);
    }

    public Account blockAccount(String iban, String reason) {
        Account a = repo.findById(iban).orElseThrow();
        a.setStatus("BLOCKED");
        return repo.save(a);
    }

    public void seedData() {
        if (repo.count() > 0) return;
        
        // Marie Dupont - cliente depuis 5 ans
        repo.save(new Account("FR7630006000011234567890189", "CUST-001", "Marie Dupont",
                "CHECKING", new BigDecimal("3250.75"), "EUR", "ACTIVE", new BigDecimal("500.00")));
        repo.save(new Account("FR7630006000011234567890289", "CUST-001", "Marie Dupont",
                "SAVINGS", new BigDecimal("15800.00"), "EUR", "ACTIVE", BigDecimal.ZERO));
        
        // Jean Martin - client junior
        repo.save(new Account("FR7612345678901234567890123", "CUST-002", "Jean Martin",
                "CHECKING", new BigDecimal("890.20"), "EUR", "ACTIVE", new BigDecimal("200.00")));
        
        // Sophie Bernard - cliente VIP
        repo.save(new Account("FR7630003000003456789012391", "CUST-003", "Sophie Bernard",
                "CHECKING", new BigDecimal("12450.00"), "EUR", "ACTIVE", new BigDecimal("2000.00")));
        repo.save(new Account("FR7630003000003456789012491", "CUST-003", "Sophie Bernard",
                "SAVINGS", new BigDecimal("85000.00"), "EUR", "ACTIVE", BigDecimal.ZERO));
        repo.save(new Account("FR7630003000003456789012591", "CUST-003", "Sophie Bernard",
                "CREDIT", new BigDecimal("-2100.00"), "EUR", "ACTIVE", new BigDecimal("10000.00")));
        
        // Ahmed Benali - client actif
        repo.save(new Account("FR7620041000018765432109876", "CUST-004", "Ahmed Benali",
                "CHECKING", new BigDecimal("4500.30"), "EUR", "ACTIVE", new BigDecimal("800.00")));
        
        // Carla Fernandez - compte bloqué (démo cas bloqué)
        repo.save(new Account("FR7610107000019876543210987", "CUST-005", "Carla Fernandez",
                "CHECKING", new BigDecimal("0.00"), "EUR", "BLOCKED", BigDecimal.ZERO));
    }
}

// ================================================================
// CONTROLLER
// ================================================================
@RestController
@RequestMapping("/accounts")
class AccountController {
    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
        this.service.seedData();
    }

    @GetMapping
    public List<Account> listAccounts(@RequestParam(required = false) String customerId) {
        return service.findAll(customerId);
    }

    @GetMapping("/{iban}")
    public ResponseEntity<Account> getAccount(@PathVariable String iban) {
        return service.findByIban(iban)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{iban}/balance")
    public ResponseEntity<Map<String, Object>> getBalance(@PathVariable String iban) {
        Optional<Account> acc = service.findByIban(iban);
        if (acc.isEmpty()) return ResponseEntity.notFound().build();
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("iban", acc.get().getIban());
        response.put("balance", acc.get().getBalance());
        response.put("currency", acc.get().getCurrency());
        response.put("availableBalance", acc.get().getBalance().add(acc.get().getOverdraftLimit()));
        response.put("overdraftLimit", acc.get().getOverdraftLimit());
        response.put("asOf", LocalDateTime.now().toString());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{iban}/block")
    public ResponseEntity<Account> blockAccount(@PathVariable String iban,
                                                 @RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(service.blockAccount(iban, body.get("reason")));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "status", "UP",
            "service", "accounts-api",
            "version", "1.0.0",
            "accountsTotal", service.findAll(null).size()
        );
    }
}
