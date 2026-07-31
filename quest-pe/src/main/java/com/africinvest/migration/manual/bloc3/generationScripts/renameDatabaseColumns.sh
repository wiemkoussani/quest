#!/bin/bash

# Validate number of arguments
if [ "$#" -ne 8 ]; then
    echo "Usage: $0 <host> <database_port> <database_name> <database_username> <database_password> <csv_file> <working_directory> <script_name>"
    exit 1
fi

# Assign variables
HOST="$1"
DB_PORT="$2"
DB_NAME="$3"
DB_USER="$4"
DB_PASSWORD="$5"
CSV_FILE="$6"
WORK_DIR="$7"
SCRIPT_NAME="$8"

LOG_FILE="${WORK_DIR}/bloc3/migration/${DB_NAME}_rename_columns.sql"

# Check if CSV file exists
if [ ! -f "$CSV_FILE" ]; then
    echo "CSV file $CSV_FILE does not exist."
    exit 1
fi

{
  echo "START TRANSACTION;"
} > "$LOG_FILE"

# Read CSV file line by line
while IFS=',' read -r OLD_TABLE_NAME TABLE_NAME OLD_COLUMN_NAME NEW_COLUMN_NAME; do
    # Skip header row
    if [[ "$OLD_TABLE_NAME" != "nom_table" ]]; then
        echo "Processing table: $OLD_TABLE_NAME, column: $OLD_COLUMN_NAME -> $NEW_COLUMN_NAME"
        "$SCRIPT_NAME" "$HOST" "$DB_PORT" "$DB_NAME" "$DB_USER" "$DB_PASSWORD" "$OLD_TABLE_NAME" "$TABLE_NAME" "$OLD_COLUMN_NAME" "$NEW_COLUMN_NAME" "$WORK_DIR"
    fi
done < "$CSV_FILE"


{
  echo "UPDATE ${DB_NAME}.db_migration SET status = true WHERE step_name = 'self dedicated columns renaming migration';"
  echo "COMMIT;"
} >> "$LOG_FILE"