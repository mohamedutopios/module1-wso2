package com.utopios.bank.customers;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@SpringBootApplication
public class CustomersApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(CustomersApiApplication.class, args);
    }
}

@Entity
@Table(name = "customers")
class Customer {
    @Id
    private String customerId;
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String birthPlace;
    private String nationality;
    private String email;
    private String phone;
    @Column(length = 500)
    private String address;
    private String city;
    private String postalCode;
    private String country;
    private String identityDocType; // PASSPORT, ID_CARD, DRIVER_LICENSE
    private String identityDocNumber;
    private LocalDate identityDocExpiry;
    private String kycStatus; // PENDING, VERIFIED, REJECTED, EXPIRED
    private LocalDate kycVerifiedAt;
    private String riskLevel; // LOW, MEDIUM, HIGH
    private String pepStatus; // NONE, PEP, RCA (Person politically exposed / Relative/Close Associate)
    private String amlStatus; // CLEAR, UNDER_REVIEW, FLAGGED
    private String segment; // RETAIL, PREMIUM, WEALTH, CORPORATE
    private LocalDateTime createdAt;

    public Customer() {}

    public Customer(String customerId, String firstName, String lastName,
                   LocalDate birthDate, String birthPlace, String nationality,
                   String email, String phone, String address, String city, String postalCode,
                   String identityDocType, String identityDocNumber, LocalDate identityDocExpiry,
                   String kycStatus, String riskLevel, String pepStatus, String segment) {
        this.customerId = customerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.birthPlace = birthPlace;
        this.nationality = nationality;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.city = city;
        this.postalCode = postalCode;
        this.country = "France";
        this.identityDocType = identityDocType;
        this.identityDocNumber = identityDocNumber;
        this.identityDocExpiry = identityDocExpiry;
        this.kycStatus = kycStatus;
        this.kycVerifiedAt = kycStatus.equals("VERIFIED") ? LocalDate.now().minusMonths(6) : null;
        this.riskLevel = riskLevel;
        this.pepStatus = pepStatus;
        this.amlStatus = "CLEAR";
        this.segment = segment;
        this.createdAt = LocalDateTime.now().minusYears(3);
    }

    // Getters/Setters
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getBirthPlace() { return birthPlace; }
    public void setBirthPlace(String birthPlace) { this.birthPlace = birthPlace; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getIdentityDocType() { return identityDocType; }
    public void setIdentityDocType(String identityDocType) { this.identityDocType = identityDocType; }
    public String getIdentityDocNumber() { return identityDocNumber; }
    public void setIdentityDocNumber(String identityDocNumber) { this.identityDocNumber = identityDocNumber; }
    public LocalDate getIdentityDocExpiry() { return identityDocExpiry; }
    public void setIdentityDocExpiry(LocalDate identityDocExpiry) { this.identityDocExpiry = identityDocExpiry; }
    public String getKycStatus() { return kycStatus; }
    public void setKycStatus(String kycStatus) { this.kycStatus = kycStatus; }
    public LocalDate getKycVerifiedAt() { return kycVerifiedAt; }
    public void setKycVerifiedAt(LocalDate kycVerifiedAt) { this.kycVerifiedAt = kycVerifiedAt; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public String getPepStatus() { return pepStatus; }
    public void setPepStatus(String pepStatus) { this.pepStatus = pepStatus; }
    public String getAmlStatus() { return amlStatus; }
    public void setAmlStatus(String amlStatus) { this.amlStatus = amlStatus; }
    public String getSegment() { return segment; }
    public void setSegment(String segment) { this.segment = segment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

interface CustomerRepository extends JpaRepository<Customer, String> {
    Optional<Customer> findByEmail(String email);
    List<Customer> findBySegment(String segment);
    List<Customer> findByRiskLevel(String riskLevel);
}

@Service
class CustomerService {
    final CustomerRepository repo;

    public CustomerService(CustomerRepository repo) {
        this.repo = repo;
    }

    public void seedData() {
        if (repo.count() > 0) return;
        
        repo.save(new Customer("CUST-001", "Marie", "Dupont",
                LocalDate.of(1985, 4, 12), "Lyon", "FR",
                "marie.dupont@example.fr", "+33612345678",
                "12 rue de la Paix", "Paris", "75002",
                "PASSPORT", "FR-PASS-15AB234", LocalDate.now().plusYears(3),
                "VERIFIED", "LOW", "NONE", "RETAIL"));
        
        repo.save(new Customer("CUST-002", "Jean", "Martin",
                LocalDate.of(1978, 11, 23), "Marseille", "FR",
                "jean.martin@example.fr", "+33687654321",
                "5 avenue Victor Hugo", "Lyon", "69002",
                "ID_CARD", "FR-ID-89CD456", LocalDate.now().plusYears(8),
                "VERIFIED", "LOW", "NONE", "RETAIL"));
        
        repo.save(new Customer("CUST-003", "Sophie", "Bernard",
                LocalDate.of(1970, 7, 5), "Bordeaux", "FR",
                "sophie.bernard@hexagone-conseil.fr", "+33698765432",
                "18 rue du Commerce", "Bordeaux", "33000",
                "PASSPORT", "FR-PASS-72EF789", LocalDate.now().plusYears(2),
                "VERIFIED", "MEDIUM", "PEP", "WEALTH"));
        
        repo.save(new Customer("CUST-004", "Ahmed", "Benali",
                LocalDate.of(1990, 2, 18), "Alger", "DZ",
                "ahmed.benali@example.fr", "+33623456789",
                "45 boulevard Saint-Michel", "Paris", "75005",
                "PASSPORT", "DZ-PASS-45GH012", LocalDate.now().plusYears(4),
                "VERIFIED", "LOW", "NONE", "RETAIL"));
        
        repo.save(new Customer("CUST-005", "Carla", "Fernandez",
                LocalDate.of(1995, 9, 30), "Lisboa", "PT",
                "carla.fernandez@example.fr", "+33634567890",
                "8 rue des Lilas", "Toulouse", "31000",
                "ID_CARD", "PT-ID-78IJ345", LocalDate.now().minusMonths(2),
                "EXPIRED", "HIGH", "NONE", "RETAIL"));
        
        // Account customer (segmentation demo)
        repo.save(new Customer("CUST-006", "Thomas", "Leroy",
                LocalDate.of(1975, 3, 14), "Rennes", "FR",
                "thomas.leroy@example.fr", "+33645678901",
                "27 place Kléber", "Strasbourg", "67000",
                "DRIVER_LICENSE", "FR-DL-11KL678", LocalDate.now().plusYears(10),
                "VERIFIED", "LOW", "NONE", "PREMIUM"));
    }
}

@RestController
@RequestMapping("/customers")
class CustomerController {
    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
        this.service.seedData();
    }

    @GetMapping
    public List<Customer> listCustomers(@RequestParam(required = false) String segment) {
        if (segment != null) {
            return service.repo.findBySegment(segment);
        }
        return service.repo.findAll();
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<Customer> getCustomer(@PathVariable String customerId) {
        return service.repo.findById(customerId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{customerId}/kyc")
    public ResponseEntity<Map<String, Object>> getKycStatus(@PathVariable String customerId) {
        Optional<Customer> c = service.repo.findById(customerId);
        if (c.isEmpty()) return ResponseEntity.notFound().build();
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("customerId", c.get().getCustomerId());
        response.put("kycStatus", c.get().getKycStatus());
        response.put("kycVerifiedAt", c.get().getKycVerifiedAt());
        response.put("riskLevel", c.get().getRiskLevel());
        response.put("pepStatus", c.get().getPepStatus());
        response.put("amlStatus", c.get().getAmlStatus());
        response.put("identityDocType", c.get().getIdentityDocType());
        response.put("identityDocNumber", c.get().getIdentityDocNumber());
        response.put("identityDocExpiry", c.get().getIdentityDocExpiry());
        response.put("documentValid", c.get().getIdentityDocExpiry().isAfter(LocalDate.now()));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-email/{email}")
    public ResponseEntity<Customer> getCustomerByEmail(@PathVariable String email) {
        return service.repo.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "status", "UP",
            "service", "customers-api",
            "version", "1.0.0",
            "customersTotal", service.repo.count()
        );
    }
}
