#!/bin/bash
# Script để test API nhanh

echo "======================================"
echo "Testing Courses Gateway API"
echo "======================================"

echo ""
echo "1. Testing GET /api/ooapi/courses..."
curl -X GET "http://localhost:9096/api/ooapi/courses?pageNumber=1&pageSize=5" \
  -H "Content-Type: application/json" \
  --max-time 30 \
  -w "\nHTTP Status: %{http_code}\n" \
  -s

echo ""
echo "======================================"
echo ""

echo "2. Testing GET /api/ooapi/courses/{id}..."
curl -X GET "http://localhost:9096/api/ooapi/courses/43371" \
  -H "Content-Type: application/json" \
  --max-time 30 \
  -w "\nHTTP Status: %{http_code}\n" \
  -s

echo ""
echo "======================================"
echo "Tests completed!"
