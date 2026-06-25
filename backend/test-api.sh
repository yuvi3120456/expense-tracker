#!/usr/bin/env bash
# End-to-end smoke test for the Expense Tracker backend.
# Usage: ./test-api.sh   (run from anywhere; assumes the app is running on localhost:8080)
#
# Requires: curl, and python3 OR jq for pretty-printing/parsing JSON (script falls back gracefully).

set -e
BASE_URL="${BASE_URL:-http://localhost:8080}"
EMAIL="smoketest_$(date +%s)@example.com"  # unique each run, so re-running never hits "duplicate email"
PASSWORD="TestPass123"

pp() { # pretty-print JSON if python3 is available, else just cat it
  if command -v python3 >/dev/null 2>&1; then python3 -m json.tool 2>/dev/null || python3 -c "import sys,json; print(json.dumps(json.load(sys.stdin), indent=2))"
  else cat
  fi
}

extract() { # extract a top-level JSON field without requiring jq: extract '"field"' <<< "$json"
  python3 -c "import sys,json; print(json.load(sys.stdin).get('$1',''))" 2>/dev/null
}

echo "=== 1. Register ($EMAIL) ==="
REGISTER_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d "{\"fullName\":\"Smoke Test\",\"email\":\"$EMAIL\",\"password\":\"$PASSWORD\"}")
echo "$REGISTER_RESPONSE" | pp

TOKEN=$(echo "$REGISTER_RESPONSE" | extract token)
if [ -z "$TOKEN" ]; then
  echo "!! No token returned from register - stopping here. Check the response above."
  exit 1
fi
AUTH_HEADER="Authorization: Bearer $TOKEN"
echo
echo "=== 2. Login (confirms credentials independently of register) ==="
curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$EMAIL\",\"password\":\"$PASSWORD\"}" | pp
echo

echo "=== 3. Reject without a token (expect 401) ==="
curl -s -o /dev/null -w "HTTP %{http_code}\n" "$BASE_URL/api/expenses"
echo

echo "=== 4. Add an expense ==="
ADD_RESPONSE=$(curl -s -X POST "$BASE_URL/api/expenses" \
  -H "Content-Type: application/json" -H "$AUTH_HEADER" \
  -d '{"amount":450.50,"category":"FOOD","description":"Weekly groceries","expenseDate":"2026-06-20"}')
echo "$ADD_RESPONSE" | pp
EXPENSE_ID=$(echo "$ADD_RESPONSE" | extract id)
echo

echo "=== 5. Add a second expense (different category, for summary testing) ==="
curl -s -X POST "$BASE_URL/api/expenses" \
  -H "Content-Type: application/json" -H "$AUTH_HEADER" \
  -d '{"amount":1200,"category":"BILLS","description":"Electricity bill","expenseDate":"2026-06-15"}' | pp
echo

echo "=== 6. Get all expenses ==="
curl -s "$BASE_URL/api/expenses" -H "$AUTH_HEADER" | pp
echo

echo "=== 7. Update expense #$EXPENSE_ID ==="
curl -s -X PUT "$BASE_URL/api/expenses/$EXPENSE_ID" \
  -H "Content-Type: application/json" -H "$AUTH_HEADER" \
  -d '{"amount":475.00,"category":"FOOD","description":"Weekly groceries (corrected)","expenseDate":"2026-06-20"}' | pp
echo

echo "=== 8. Search expenses (keyword=groceries) ==="
curl -s "$BASE_URL/api/expenses/search?keyword=groceries" -H "$AUTH_HEADER" | pp
echo

echo "=== 9. Category-wise summary ==="
curl -s "$BASE_URL/api/expenses/category-summary" -H "$AUTH_HEADER" | pp
echo

echo "=== 10. Monthly summary (2026-06) ==="
curl -s "$BASE_URL/api/expenses/monthly-summary?year=2026&month=6" -H "$AUTH_HEADER" | pp
echo

echo "=== 11. Dashboard ==="
curl -s "$BASE_URL/api/expenses/dashboard" -H "$AUTH_HEADER" | pp
echo

echo "=== 12. Delete expense #$EXPENSE_ID ==="
curl -s -o /dev/null -w "HTTP %{http_code} (expect 204)\n" -X DELETE "$BASE_URL/api/expenses/$EXPENSE_ID" -H "$AUTH_HEADER"
echo

echo "=== Done. If every step above returned sensible JSON (and step 3 was 401, step 12 was 204), the backend is solid. ==="
