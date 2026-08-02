#!/bin/bash
# Gia lap 100 nguoi dung CUNG LUC bam mua 1 san pham chi con 1 mon trong kho.
# Cach dung: ./load-test.sh [product_id] [so_luong_request]
# Vi du:     ./load-test.sh 1 100

PRODUCT_ID=${1:-1}
TOTAL_REQUESTS=${2:-100}
URL="http://localhost:8081/api/v1/products/${PRODUCT_ID}/buy"

echo "=========================================================="
echo " Gia lap ${TOTAL_REQUESTS} nguoi dung CUNG LUC mua san pham id=${PRODUCT_ID}"
echo " URL: ${URL}"
echo "=========================================================="

echo "Ton kho TRUOC khi test:"
curl -s "http://localhost:8081/api/v1/products/${PRODUCT_ID}" | python3 -m json.tool 2>/dev/null \
  || curl -s "http://localhost:8081/api/v1/products/${PRODUCT_ID}"
echo ""
echo ""

# Ban song song bang xargs -P (chay toi da nhieu tien trinh cung luc)
seq 1 "${TOTAL_REQUESTS}" | xargs -P "${TOTAL_REQUESTS}" -I {} \
  curl -s -X POST "${URL}" -o /tmp/flashsale_result_{}.json

SUCCESS_COUNT=$(grep -l "thanh cong" /tmp/flashsale_result_*.json 2>/dev/null | wc -l)
FAIL_COUNT=$(grep -l "het hang" /tmp/flashsale_result_*.json 2>/dev/null | wc -l)

echo "=========================================================="
echo " KET QUA:"
echo " - So nguoi MUA THANH CONG : ${SUCCESS_COUNT}"
echo " - So nguoi nhan 'HET HANG': ${FAIL_COUNT}"
echo "=========================================================="
echo ""
echo "Ton kho SAU khi test (ky vong = 0):"
curl -s "http://localhost:8081/api/v1/products/${PRODUCT_ID}" | python3 -m json.tool 2>/dev/null \
  || curl -s "http://localhost:8081/api/v1/products/${PRODUCT_ID}"
echo ""

# Don dep file tam
rm -f /tmp/flashsale_result_*.json
