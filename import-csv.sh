#!/bin/bash

# Script to import CSV data into the messaging app
# Usage: ./import-csv.sh [path-to-csv-file]

CSV_PATH=${1:-"GeneralistRails_Project_MessageData.csv"}
API_URL=${API_URL:-"http://localhost:8080/api"}

echo "Importing CSV file: $CSV_PATH"
echo "API URL: $API_URL"

# Get absolute path
ABS_PATH=$(realpath "$CSV_PATH")

if [ ! -f "$ABS_PATH" ]; then
    echo "Error: CSV file not found at $ABS_PATH"
    exit 1
fi

echo "Sending import request..."

curl -X POST "$API_URL/import/csv/path" \
  -H "Content-Type: application/json" \
  -d "{\"path\": \"$ABS_PATH\"}"

echo ""
echo "Import completed!"

