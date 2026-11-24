#!/usr/bin/env bash
# Database backup script for RupiBook
# Run this before ANY schema migration
# Usage: ./backup_db.sh [DB_PASSWORD]

set -euo pipefail

PROJECT_REF="isqvbtclykhixguxtlkd"
DB_HOST="db.${PROJECT_REF}.supabase.co"
DB_PORT="5432"
DB_NAME="postgres"
DB_USER="postgres"

TIMESTAMP=$(date +%F_%H-%M-%S)
BACKUP_DIR="$(dirname "$0")"
SQL_FILE="${BACKUP_DIR}/rupibook_backup_${TIMESTAMP}.sql"
CSV_DIR="${BACKUP_DIR}/csv/${TIMESTAMP}"

echo "=== RupiBook Database Backup ==="
echo "Project: ${PROJECT_REF}"
echo "Timestamp: ${TIMESTAMP}"
echo ""

# Get password
if [ $# -eq 1 ]; then
  DB_PASSWORD="$1"
else
  echo "Enter Supabase DB password (set during project creation):"
  read -s DB_PASSWORD
  echo ""
fi

if [ -z "${DB_PASSWORD}" ]; then
  echo "ERROR: Password required"
  exit 1
fi

export PGPASSWORD="${DB_PASSWORD}"

echo "1. Testing connection..."
if command -v pg_isready >/dev/null 2>&1; then
  pg_isready -h "${DB_HOST}" -p "${DB_PORT}" -U "${DB_USER}" -d "${DB_NAME}" || {
    echo "ERROR: Cannot connect to database"
    exit 1
  }
else
  # Fallback: test with psql
  psql -h "${DB_HOST}" -p "${DB_PORT}" -U "${DB_USER}" -d "${DB_NAME}" -c "SELECT 1" >/dev/null 2>&1 || {
    echo "ERROR: Cannot connect to database (psql test failed)"
    exit 1
  }
fi

echo "2. Full SQL dump (schema + data)..."
pg_dump -h "${DB_HOST}" -p "${DB_PORT}" -U "${DB_USER}" -d "${DB_NAME}" \
  --verbose --no-password --format=plain \
  > "${SQL_FILE}"

echo "   Saved: ${SQL_FILE}"
echo "   Size: $(du -h "${SQL_FILE}" | cut -f1)"

echo "3. CSV export per table..."
mkdir -p "${CSV_DIR}"

TABLES=(
  "books"
  "categories"
  "sources"
  "payment_modes"
  "expenses"
  "budgets"
  "autopay"
  "ingest_keys"
  "notifications"
)

for TABLE in "${TABLES[@]}"; do
  echo "   Exporting ${TABLE}..."
  psql -h "${DB_HOST}" -p "${DB_PORT}" -U "${DB_USER}" -d "${DB_NAME}" \
    -c "\copy (SELECT * FROM public.${TABLE}) TO '${CSV_DIR}/${TABLE}.csv' WITH CSV HEADER"
done

echo "   CSV files in: ${CSV_DIR}"

echo "4. Verifying backup..."
TABLE_COUNT=$(psql -h "${DB_HOST}" -p "${DB_PORT}" -U "${DB_USER}" -d "${DB_NAME}" -t -c "SELECT count(*) FROM information_schema.tables WHERE table_schema = 'public';")
echo "   Tables in DB: ${TABLE_COUNT}"

echo ""
echo "=== Backup Complete ==="
echo "SQL: ${SQL_FILE}"
echo "CSV: ${CSV_DIR}/"
echo ""
echo "To restore on a new project:"
echo "  psql -h <new-host> -U postgres -d postgres -f ${SQL_FILE}"
echo ""
echo "IMPORTANT: Store the SQL file securely. It contains all your data."