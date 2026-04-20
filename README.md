# UtopiosBank — Stack backend pour formations WSO2 APIM

5 microservices Spring Boot professionnels + WSO2 APIM 4.3, prêts pour les démos de formation.

## Architecture

```
┌────────────────────────────────────────────────────────────────┐
│                      WSO2 API Manager 4.3                      │
│   Publisher · DevPortal · Admin · Carbon · Gateway             │
└────────────────────────────┬───────────────────────────────────┘
                             │ DNS Docker interne
        ┌────────────────────┼────────────────────┐
        │                    │                    │
        ▼                    ▼                    ▼
  ┌──────────┐       ┌────────────────┐    ┌──────────────┐
  │ Accounts │       │  Transactions  │    │  Customers   │
  │   :8081  │       │     :8082      │    │    :8083     │
  └──────────┘       └────────────────┘    └──────────────┘
        ▼                    ▼                    ▼
  ┌──────────────┐     ┌─────────────────┐
  │Credit Scoring│     │  Notifications  │
  │    :8084     │     │     :8085       │
  └──────────────┘     └─────────────────┘
```

## Démarrage

```bash
chmod +x start.sh stop.sh
./start.sh
```

Premier démarrage : 8-12 min (build Maven + pull WSO2).
Démarrages suivants : 3 min.

## URLs

**Portails WSO2 (admin/admin) :**
- Publisher : https://localhost:9443/publisher
- DevPortal : https://localhost:9443/devportal
- Admin : https://localhost:9443/admin
- Carbon : https://localhost:9443/carbon

**Backends directs (accessibles depuis votre Mac) :**
- http://localhost:8081/swagger-ui.html → Accounts
- http://localhost:8082/swagger-ui.html → Transactions
- http://localhost:8083/swagger-ui.html → Customers
- http://localhost:8084/swagger-ui.html → Credit Scoring
- http://localhost:8085/swagger-ui.html → Notifications

**Backends depuis WSO2 (DNS interne Docker) :**
- http://accounts-api:8080
- http://transactions-api:8080
- http://customers-api:8080
- http://credit-scoring-api:8080
- http://notifications-api:8080

## Données de démo

### 6 clients avec segmentations variées

| ID | Nom | Segment | KYC | Risque | Note |
|----|-----|---------|-----|--------|------|
| CUST-001 | Marie Dupont | RETAIL | VERIFIED | LOW | Cliente standard |
| CUST-002 | Jean Martin | RETAIL | VERIFIED | LOW | Client junior |
| CUST-003 | Sophie Bernard | WEALTH | VERIFIED | MEDIUM | VIP, statut PEP |
| CUST-004 | Ahmed Benali | RETAIL | VERIFIED | LOW | Client actif |
| CUST-005 | Carla Fernandez | RETAIL | **EXPIRED** | HIGH | Compte bloqué, KYC expiré |
| CUST-006 | Thomas Leroy | PREMIUM | VERIFIED | LOW | Client premium |

### 8 comptes avec IBAN français réalistes

| IBAN | Propriétaire | Type | Solde |
|------|-------------|------|-------|
| FR7630006000011234567890189 | Marie Dupont | CHECKING | 3 250,75 € |
| FR7630006000011234567890289 | Marie Dupont | SAVINGS | 15 800,00 € |
| FR7612345678901234567890123 | Jean Martin | CHECKING | 890,20 € |
| FR7630003000003456789012391 | Sophie Bernard | CHECKING | 12 450,00 € |
| FR7630003000003456789012491 | Sophie Bernard | SAVINGS | 85 000,00 € |
| FR7630003000003456789012591 | Sophie Bernard | CREDIT | -2 100,00 € |
| FR7620041000018765432109876 | Ahmed Benali | CHECKING | 4 500,30 € |
| FR7610107000019876543210987 | Carla Fernandez | CHECKING | 0 € (BLOQUÉ) |

### 18+ transactions historiques réalistes

- Virements, prélèvements, paiements CB
- Catégories : FOOD, TRANSPORT, SALARY, UTILITIES, HEALTH, etc.
- Statuts : COMPLETED, PENDING, REJECTED

### Scoring crédit pré-calculé

| Client | Score | Rating | Niveau de risque |
|--------|-------|--------|------------------|
| CUST-001 Marie | 742 | A | LOW |
| CUST-002 Jean | 630 | BB | MEDIUM |
| CUST-003 Sophie | 810 | AAA | LOW |
| CUST-004 Ahmed | 685 | BBB | LOW |
| CUST-005 Carla | 420 | C | HIGH |
| CUST-006 Thomas | 795 | AA | LOW |

## Tests rapides (healthchecks)

```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8084/actuator/health
curl http://localhost:8085/actuator/health
```

## Exemples d'appels directs aux backends

```bash
# Liste des comptes de Marie Dupont
curl "http://localhost:8081/accounts?customerId=CUST-001" | jq

# Historique transactions de son compte principal
curl "http://localhost:8082/transactions?iban=FR7630006000011234567890189&limit=10" | jq

# Données KYC de Sophie (VIP PEP)
curl http://localhost:8083/customers/CUST-003/kyc | jq

# Score crédit d'Ahmed
curl http://localhost:8084/credit-scoring/score/CUST-004 | jq

# Simuler un dossier de prêt pour Carla (sera refusé)
curl -X POST http://localhost:8084/credit-scoring/evaluate \
  -H "Content-Type: application/json" \
  -d '{"customerId":"CUST-005","requestedAmount":15000,"termMonths":48,"purpose":"Voiture"}' | jq
```

## Reset

```bash
./stop.sh          # Arrêt simple
./stop.sh --reset  # Reset complet (efface volumes + images)
```

---
© Utopios / MA-IT Consulting
