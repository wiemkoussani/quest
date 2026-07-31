#!/bin/bash

set -euo pipefail

# -------------------------
# 🔹 Prompt or Args Parsing
# -------------------------

if [ $# -lt 8 ]; then
    read -r -p "🔹 Enter database host: " HOST
    read -r -p "🔹 Enter database port: " DB_PORT
    read -r -p "🔹 Enter database name: " DB_NAME
    read -r -p "🔹 Enter database user: " DB_USER
    read -r -p "🔹 Enter database password: " DB_PASSWORD
    read -r -p "🔹 Enter path to CSV file: " CSV_FILE
    read -r -p "🔹 Enter work directory: " WORK_DIR
    read -r -p "🔹 Enter renaming script name: " SCRIPT_NAME
else
    HOST="$1"
    DB_PORT="$2"
    DB_NAME="$3"
    DB_USER="$4"
    DB_PASSWORD="$5"
    CSV_FILE="$6"
    WORK_DIR="$7"
    SCRIPT_NAME="$8"
fi

# -------------------------
#  Paths and Constants
# -------------------------

MIGRATION_DIR="${WORK_DIR}/bloc2/migration"
OUTPUT_FILE="${MIGRATION_DIR}/${DB_NAME}_temp.csv"
INPUT_SQL="${MIGRATION_DIR}/${DB_NAME}_script.sql"
OUTPUT_SQL="${MIGRATION_DIR}/${DB_NAME}_migration_script.sql"
TEMP_SQL="${MIGRATION_DIR}/${DB_NAME}_temp.sql"
MAPPING_FILE="${MIGRATION_DIR}/${DB_NAME}_mapping.csv"
DUPLICATE_KEYS_FILE="${MIGRATION_DIR}/${DB_NAME}_duplicated_keys.csv"
SORTED_MAPPING_FILE="${MIGRATION_DIR}/${DB_NAME}_sorted_mapping.csv"

# -------------------------
#  Initial Validations
# -------------------------

if [ -z "$DB_NAME" ] || [ -z "$CSV_FILE" ]; then
    echo "❌ Error: Database name and CSV file path are required."
    exit 1
fi

if [ ! -f "$CSV_FILE" ]; then
    echo "❌ Error: CSV file '$CSV_FILE' not found!"
    exit 1
fi

echo " Starting auto-renaming script for database '$DB_NAME'..."

# -------------------------
# 🧹 Clean & Deduplicate CSV
# -------------------------

awk -F, '
BEGIN { OFS = "," } 
{ 
    gsub(/^[ \t]+|[ \t]+$/, "", $2); 
    if ($2 != "") { 
        key = $2; 
        count[key]++; 
        lines[key] = $0; 
    } 
} 
END { 
    for (key in lines) { 
        if (count[key] == 1) { 
            print lines[key] > "'"$OUTPUT_FILE"'"; 
        } else { 
            print key > "'"$DUPLICATE_KEYS_FILE"'"; 
        } 
    } 
}' "$CSV_FILE"

if [ ! -s "$OUTPUT_FILE" ]; then
    echo " Error: Mapping file '$OUTPUT_FILE' is empty or missing."
    exit 1
fi

# -------------------------
#  Load Mapping into Map
# -------------------------

declare -A my_map
while IFS=',' read -r old_name new_name; do
    old_name=$(echo "$old_name" | xargs)
    new_name=$(echo "$new_name" | xargs)
    if [[ -n "$old_name" && -n "$new_name" ]]; then
        my_map["$old_name"]="$new_name"
    fi
done < "$OUTPUT_FILE"

> "$MAPPING_FILE"

# -------------------------
#  Rename Tables
# -------------------------

for old_name in "${!my_map[@]}"; do
    new_name="${my_map[$old_name]}"
    echo "$old_name,$new_name" >> "$MAPPING_FILE"
    
    if [ "$old_name" != "$new_name" ]; then
        echo " Renaming '$old_name' to '$new_name'..."
        "$SCRIPT_NAME" "$HOST" "$DB_PORT" "$DB_NAME" "$DB_USER" "$DB_PASSWORD" "$old_name" "$new_name" "$WORK_DIR"
        if [ $? -eq 0 ]; then
            echo " Successfully renamed."
        else
            echo " Error renaming '$old_name'."
            exit 1
        fi
    else
        echo " Skipped: '$old_name' and '$new_name' are identical."
    fi
done

# -------------------------
#  Validate & Extract SQL
# -------------------------

if [ ! -s "$INPUT_SQL" ]; then
    echo "❌ Error: SQL file '$INPUT_SQL' is empty or not found."
    exit 1
fi

echo " Reorganizing SQL commands..."

grep "LEFT JOIN" "$INPUT_SQL" > "${MIGRATION_DIR}/${DB_NAME}_set_null.sql" || true
grep "DROP FOREIGN KEY" "$INPUT_SQL" > "${MIGRATION_DIR}/${DB_NAME}_drop_fk.sql" || true
grep "RENAME TABLE" "$INPUT_SQL" > "${MIGRATION_DIR}/${DB_NAME}_rename_tables.sql" || true
grep "ADD CONSTRAINT" "$INPUT_SQL" > "${MIGRATION_DIR}/${DB_NAME}_add_fk.sql" || true
grep -v -E "DROP FOREIGN KEY|LEFT JOIN|RENAME TABLE|ADD CONSTRAINT" "$INPUT_SQL" > "$TEMP_SQL" || true

cp "${MIGRATION_DIR}/${DB_NAME}_add_fk.sql" "${MIGRATION_DIR}/${DB_NAME}_add_fk_temp.sql"

# -------------------------
#  Replace Names in SQL
# -------------------------

sort -t',' -k1,1 -r --field-separator=',' "$MAPPING_FILE" > "$SORTED_MAPPING_FILE"

while IFS=',' read -r old_name new_name; do
    if [[ -z "$old_name" || -z "$new_name" ]]; then
        echo " Skipping empty line in mapping file."
        continue
    fi
    if [[ -f "$DUPLICATE_KEYS_FILE" && $(grep -Fx "$new_name" "$DUPLICATE_KEYS_FILE") ]]; then
        echo " Skipping '$new_name': found in duplicate keys file."
        continue
    fi

    escaped_old=$(printf '%s\n' "$old_name" | sed -e 's/[]\/$*.^[]/\\&/g')
    escaped_new=$(printf '%s\n' "$new_name" | sed -e 's/[]\/$*.^[]/\\&/g')

    sed -i "s/\(\b$DB_NAME\.\)$escaped_old\([ ,);\n]\)/\1$escaped_new\2/g" "${MIGRATION_DIR}/${DB_NAME}_add_fk_temp.sql"

    echo " Replaced '$old_name' with '$new_name'"
done < "$SORTED_MAPPING_FILE"

# -------------------------
#  Final Output
# -------------------------

{
  echo "START TRANSACTION;"

  cat \
    "${MIGRATION_DIR}/${DB_NAME}_set_null.sql" \
    "${MIGRATION_DIR}/${DB_NAME}_drop_fk.sql" \
    "${MIGRATION_DIR}/${DB_NAME}_rename_tables.sql" \
    "$TEMP_SQL" \
    "${MIGRATION_DIR}/${DB_NAME}_add_fk_temp.sql"

  echo "UPDATE ${DB_NAME}.db_migration SET status = true WHERE step_name = 'self dedicated tables renaming migration';"
  echo "COMMIT;"
} > "$OUTPUT_SQL"

# -------------------------
#  Cleanup
# -------------------------

rm -f \
  "${MIGRATION_DIR}/${DB_NAME}_set_null.sql" \
  "${MIGRATION_DIR}/${DB_NAME}_drop_fk.sql" \
  "${MIGRATION_DIR}/${DB_NAME}_rename_tables.sql" \
  "${MIGRATION_DIR}/${DB_NAME}_add_fk.sql" \
  "${MIGRATION_DIR}/${DB_NAME}_add_fk_temp.sql" \
  "$TEMP_SQL" \
  "$MAPPING_FILE" \
  "$INPUT_SQL" \
  "$OUTPUT_FILE" \
  "$SORTED_MAPPING_FILE"

# -------------------------
#  Done
# -------------------------

echo " Migration completed successfully."
echo " Final SQL script: $OUTPUT_SQL"