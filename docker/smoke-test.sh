#!/usr/bin/env bash
set -euo pipefail

BASE_URL=${BASE_URL:-http://localhost:8080}
EMAIL="smoke$(date +%s)@example.com"

wait_health() {
  local url=$1
  for _ in {1..90}; do
    if curl -sf "$url" >/dev/null; then
      return 0
    fi
    sleep 2
  done
  return 1
}

post_with_retries() {
  local url=$1
  local payload=$2
  local auth_header=${3:-}
  local body=""
  local code=""
  for _ in {1..20}; do
    local tmp
    tmp=$(mktemp)
    if [[ -n "$auth_header" ]]; then
      code=$(curl -sS -o "$tmp" -w '%{http_code}' -X POST "$url" \
        -H "Authorization: Bearer $auth_header" \
        -H 'Content-Type: application/json' \
        -d "$payload")
    else
      code=$(curl -sS -o "$tmp" -w '%{http_code}' -X POST "$url" \
        -H 'Content-Type: application/json' \
        -d "$payload")
    fi
    body=$(cat "$tmp")
    rm -f "$tmp"
    if [[ "$code" =~ ^20[01]$ ]]; then
      echo "$body"
      return 0
    fi
    sleep 2
  done
  echo "Request failed: POST $url" >&2
  echo "$body" >&2
  return 1
}

echo "[1/5] Health checks"
wait_health "$BASE_URL/actuator/health"

echo "[2/5] Create user"
USER_RESP=$(post_with_retries \
  "$BASE_URL/api/users" \
  "{\"fullName\":\"Smoke User\",\"email\":\"$EMAIL\",\"password\":\"password\"}")
USER_ID=$(echo "$USER_RESP" | sed -E 's/.*"id":([0-9]+).*/\1/')

echo "[3/5] Issue JWT"
TOKEN_RESP=$(post_with_retries \
  "$BASE_URL/api/users/auth/token" \
  "{\"email\":\"$EMAIL\",\"password\":\"password\"}")
TOKEN=$(echo "$TOKEN_RESP" | sed -E 's/.*"accessToken":"([^"]+)".*/\1/')

echo "[4/5] Create product"
PRODUCT_RESP=$(post_with_retries \
  "$BASE_URL/api/products" \
  '{"name":"Smoke Product","description":"Test","price":100.0,"stock":10}' \
  "$TOKEN")
PRODUCT_ID=$(echo "$PRODUCT_RESP" | sed -E 's/.*"id":([0-9]+).*/\1/')

echo "[5/5] Create order"
post_with_retries \
  "$BASE_URL/api/orders" \
  "{\"userId\":$USER_ID,\"productId\":$PRODUCT_ID,\"quantity\":1}" \
  "$TOKEN" >/dev/null

echo "Smoke test passed"
