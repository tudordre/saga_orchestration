#!/bin/bash
set -e

poll_order() {
  local id="$1"
  local expected="$2"
  local label="$3"
  local status=""
  for i in $(seq 1 20); do
    status=$(curl -sf "http://localhost:8080/api/orders/$id" | python3 -c "import sys,json; print(json.load(sys.stdin)['status'])")
    echo "[$label attempt $i] status=$status"
    if [ "$status" = "$expected" ]; then
      echo "PASS: $label -> $expected"
      return 0
    fi
    sleep 2
  done
  echo "FAIL: $label expected $expected, got $status"
  return 1
}

docker ps --format '{{.Names}} {{.Status}}' | grep orchestrator || true
echo

echo '=== HAPPY PATH ==='
RESP=$(curl -sf -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"customer-1","items":[{"productId":1,"quantity":1}]}')
echo "$RESP" | python3 -m json.tool
ORDER_ID=$(echo "$RESP" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")
poll_order "$ORDER_ID" COMPLETED "happy-path"

echo
echo '=== PAYMENT FAILURE ==='
RESP=$(curl -sf -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"customer-1","items":[{"productId":1,"quantity":1}],"simulateFailureStep":"payment"}')
ORDER_ID=$(echo "$RESP" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")
poll_order "$ORDER_ID" CANCELLED "payment-fail"

echo
echo '=== INVENTORY FAILURE ==='
RESP=$(curl -sf -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"customer-1","items":[{"productId":1,"quantity":1}],"simulateFailureStep":"inventory"}')
ORDER_ID=$(echo "$RESP" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")
poll_order "$ORDER_ID" CANCELLED "inventory-fail"

echo
echo '=== SHIPPING FAILURE ==='
RESP=$(curl -sf -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"customer-1","items":[{"productId":1,"quantity":1}],"simulateFailureStep":"shipping"}')
ORDER_ID=$(echo "$RESP" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")
poll_order "$ORDER_ID" CANCELLED "shipping-fail"

echo
echo '=== INSUFFICIENT STOCK ==='
RESP=$(curl -sf -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"customer-1","items":[{"productId":1,"quantity":9999}]}')
ORDER_ID=$(echo "$RESP" | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")
poll_order "$ORDER_ID" CANCELLED "insufficient-stock"

echo
echo 'ALL TESTS PASSED'
