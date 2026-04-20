package com.utopios.bank.notifications;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.*;

@SpringBootApplication
public class NotificationsApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationsApiApplication.class, args);
    }
}

@Entity
@Table(name = "notifications")
class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String notificationId;
    private String customerId;
    private String channel; // EMAIL, SMS, PUSH
    private String type; // TRANSACTION_ALERT, LOGIN_ALERT, DOCUMENT_EXPIRY, MARKETING
    private String subject;
    @Column(length = 1000)
    private String message;
    private String status; // QUEUED, SENT, DELIVERED, FAILED, READ
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;

    public Notification() {}
    
    public Notification(String customerId, String channel, String type,
                       String subject, String message, String status) {
        this.notificationId = "NOTIF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.customerId = customerId;
        this.channel = channel;
        this.type = type;
        this.subject = subject;
        this.message = message;
        this.status = status;
        this.createdAt = LocalDateTime.now();
        if ("SENT".equals(status) || "DELIVERED".equals(status)) {
            this.sentAt = this.createdAt.plusSeconds(2);
        }
    }

    public Long getId() { return id; }
    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
}

interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByCustomerIdOrderByCreatedAtDesc(String customerId);
    Optional<Notification> findByNotificationId(String notificationId);
}

@RestController
@RequestMapping("/notifications")
class NotificationController {
    private final NotificationRepository repo;

    public NotificationController(NotificationRepository repo) {
        this.repo = repo;
        seedData();
    }

    private void seedData() {
        if (repo.count() > 0) return;
        
        repo.save(new Notification("CUST-001", "EMAIL", "TRANSACTION_ALERT",
                "Virement SEPA reçu",
                "Bonjour Marie, un virement de 2850,00 EUR a été crédité sur votre compte FR76 3000 6000 ...",
                "DELIVERED"));
        repo.save(new Notification("CUST-001", "PUSH", "LOGIN_ALERT",
                "Nouvelle connexion détectée",
                "Connexion depuis Paris, France à 09:23 le 15/04/2026",
                "DELIVERED"));
        repo.save(new Notification("CUST-003", "EMAIL", "DOCUMENT_EXPIRY",
                "Vos documents KYC expirent bientôt",
                "Votre passeport expire dans 90 jours. Merci de le mettre à jour.",
                "DELIVERED"));
        repo.save(new Notification("CUST-005", "SMS", "DOCUMENT_EXPIRY",
                "Document identité expiré",
                "Votre pièce d'identité est expirée depuis 2 mois. Votre compte est limité.",
                "SENT"));
        repo.save(new Notification("CUST-002", "EMAIL", "MARKETING",
                "Offre exclusive : prêt personnel à 3.5%",
                "Jean, profitez de notre offre printemps sur les prêts personnels.",
                "QUEUED"));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> sendNotification(@RequestBody Map<String, String> body) {
        String customerId = body.get("customerId");
        String channel = body.getOrDefault("channel", "EMAIL");
        String type = body.getOrDefault("type", "GENERIC");
        String subject = body.get("subject");
        String message = body.get("message");
        
        if (customerId == null || subject == null || message == null) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "customerId, subject, message are required"
            ));
        }
        
        Notification n = new Notification(customerId, channel, type, subject, message, "QUEUED");
        Notification saved = repo.save(n);
        
        // Simulate async send
        saved.setStatus("SENT");
        saved.setSentAt(LocalDateTime.now());
        repo.save(saved);
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("notificationId", saved.getNotificationId());
        response.put("status", saved.getStatus());
        response.put("channel", saved.getChannel());
        response.put("queuedAt", saved.getCreatedAt());
        response.put("sentAt", saved.getSentAt());
        response.put("_demo_notice", "Notification SIMULÉE - pas d'envoi réel");
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public List<Notification> listNotifications(@RequestParam(required = false) String customerId) {
        if (customerId != null) {
            return repo.findByCustomerIdOrderByCreatedAtDesc(customerId);
        }
        return repo.findAll();
    }

    @GetMapping("/{notificationId}")
    public ResponseEntity<Notification> getNotification(@PathVariable String notificationId) {
        return repo.findByNotificationId(notificationId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "status", "UP",
            "service", "notifications-api",
            "version", "1.0.0",
            "notificationsTotal", repo.count()
        );
    }
}
