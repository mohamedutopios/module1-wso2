#!/bin/bash
# minimal-diag.sh

set +e  # ne pas stopper sur erreur

echo "═══════════════════════════════════════════"
echo "  Diagnostic minimal Frank 403"
echo "═══════════════════════════════════════════"

# ============================================
# 1. DCR
# ============================================
echo ""
echo "━━━ [1] DCR ━━━"
DCR=$(curl -k -s -u admin:admin \
  -H "Content-Type: application/json" \
  -X POST "https://localhost:9443/client-registration/v0.17/register" \
  -d '{
    "callbackUrl": "www.utopios.com",
    "clientName": "diag-'$(date +%s)'",
    "owner": "admin",
    "grantType": "password refresh_token",
    "saasApp": true
  }')

CLIENT=$(echo "$DCR" | jq -r .clientId)
SECRET=$(echo "$DCR" | jq -r .clientSecret)
echo "CLIENT: $CLIENT"
[[ -z "$CLIENT" || "$CLIENT" == "null" ]] && { echo "❌ DCR failed"; echo "$DCR"; exit 1; }

# ============================================
# 2. Rôles de Frank via SCIM
# ============================================
echo ""
echo "━━━ [2] Rôles assignés à frank.auditeur ━━━"
FRANK=$(curl -k -s -u admin:admin \
  "https://localhost:9443/scim2/Users?filter=userName+eq+frank.auditeur")

echo "$FRANK" | jq -r '.Resources[0].groups[]?.display' 2>/dev/null

# ============================================
# 3. Lire le tenant-conf pour voir les scopes mappés à auditor
# ============================================
echo ""
echo "━━━ [3] Token admin ━━━"
TOKEN_ADMIN=$(curl -k -s -X POST "https://localhost:9443/oauth2/token" \
  -u "$CLIENT:$SECRET" \
  -d "grant_type=password&username=admin&password=admin&scope=apim:admin apim:tenant_config_view" \
  | jq -r .access_token)

[[ -z "$TOKEN_ADMIN" || "$TOKEN_ADMIN" == "null" ]] && { echo "❌ Token admin failed"; exit 1; }
echo "OK"

echo ""
echo "━━━ [4] Scopes mappés à Internal/auditor dans tenant-conf ━━━"
curl -k -s -H "Authorization: Bearer $TOKEN_ADMIN" \
  "https://localhost:9443/api/am/admin/v4/tenant-config" \
  | jq -r '.RESTAPIScopes.Scope[] | select(.Roles | contains("Internal/auditor")) | "\(.Name)\t\(.Roles)"' \
  | column -t -s $'\t'

# ============================================
# 5. Tenter un token pour Frank
# ============================================
echo ""
echo "━━━ [5] Token Frank avec scope=apim:api_view ━━━"
TOKEN_FRANK_RESP=$(curl -k -s -X POST "https://localhost:9443/oauth2/token" \
  -u "$CLIENT:$SECRET" \
  -d "grant_type=password&username=frank.auditeur&password=Utopios@2026&scope=apim:api_view")

echo "$TOKEN_FRANK_RESP" | jq .

TOKEN_FRANK=$(echo "$TOKEN_FRANK_RESP" | jq -r .access_token)

if [[ -n "$TOKEN_FRANK" && "$TOKEN_FRANK" != "null" ]]; then
  echo ""
  echo "━━━ [6] Test GET /apis avec token Frank ━━━"
  curl -k -s -w "\n\nHTTP CODE: %{http_code}\n" \
    -H "Authorization: Bearer $TOKEN_FRANK" \
    "https://localhost:9443/api/am/publisher/v4/apis?limit=3" \
    | head -50
fi

echo ""
echo "═══════════════════════════════════════════"
echo "  FIN - colle cette sortie complète au chat"
echo "═══════════════════════════════════════════"