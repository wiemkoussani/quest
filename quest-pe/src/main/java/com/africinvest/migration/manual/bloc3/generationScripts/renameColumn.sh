#!/bin/bash

# Validate number of arguments
if [ "$#" -ne 10 ]; then
    echo "Usage: $0 <host> <database_port> <database_name> <database_username> <database_password> <old_table_name> <table_name> <old_column_name> <new_column_name> <work_dir>"
    exit 1
fi

# Assign variables
HOST="$1"
DB_PORT="$2"
DATABASE_NAME="$3"
DB_USER="$4"
DB_PASSWORD="$5"
OLD_TABLE_NAME="$6"
TABLE_NAME="$7"
OLD_COLUMN_NAME="$8"
NEW_COLUMN_NAME="$9"
WORK_DIR="${10}"

SQL_FILE="${WORK_DIR}/bloc3/migration/${DATABASE_NAME}_rename_columns.sql"

# Trim whitespace and remove carriage returns
TABLE_NAME=$(echo "$TABLE_NAME" | awk '{$1=$1};1')
OLD_TABLE_NAME=$(echo "$OLD_TABLE_NAME" | awk '{$1=$1};1')
OLD_COLUMN_NAME=$(echo "$OLD_COLUMN_NAME" | awk '{$1=$1};1')
NEW_COLUMN_NAME=$(echo "$NEW_COLUMN_NAME" | tr -d '\r')

echo "Creating and storing SQL queries in $SQL_FILE"

# Execute MySQL block to generate rename column queries
mysql -u "$DB_USER" -p"$DB_PASSWORD" -h "$HOST" -P "$DB_PORT" -D "$DATABASE_NAME" <<EOF >> "$SQL_FILE"
DELIMITER //

DROP PROCEDURE IF EXISTS GenerateRenameColumnQueries;

CREATE PROCEDURE GenerateRenameColumnQueries(
    IN p_database_name VARCHAR(255),
    IN p_old_table_name VARCHAR(255),
    IN p_table_name VARCHAR(255),
    IN p_old_column_name VARCHAR(255),
    IN p_new_column_name VARCHAR(255))
BEGIN
    DECLARE column_exists INT DEFAULT 0;
    DECLARE column_type VARCHAR(255);

    -- Check if the column exists and get its data type
    SELECT COUNT(*), MAX(DATA_TYPE)
    INTO column_exists, column_type
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = p_database_name
      AND TABLE_NAME = p_old_table_name
      AND COLUMN_NAME = p_old_column_name;

    IF column_exists != 0 THEN
        -- Temporary table to hold generated SQL statements
        CREATE TEMPORARY TABLE temp_queries (query_text TEXT);

        -- Disable foreign key checks
        INSERT INTO temp_queries VALUES ('SET FOREIGN_KEY_CHECKS = 0;');

        -- Generate column rename query
        INSERT INTO temp_queries (query_text)
        VALUES (
            CONCAT(
                'ALTER TABLE ', p_database_name, '.', p_table_name,
                ' CHANGE COLUMN ', p_old_column_name, ' ', p_new_column_name, ' ', column_type, ';'
            )
        );

        -- Re-enable foreign key checks
        INSERT INTO temp_queries VALUES ('SET FOREIGN_KEY_CHECKS = 1;');

        -- Output the generated queries
        SELECT query_text FROM temp_queries WHERE query_text IS NOT NULL;

        -- Drop the temporary table
        DROP TEMPORARY TABLE IF EXISTS temp_queries;
    END IF;
END //

DELIMITER ;

CALL GenerateRenameColumnQueries('$DATABASE_NAME','$OLD_TABLE_NAME', '$TABLE_NAME', '$OLD_COLUMN_NAME', '$NEW_COLUMN_NAME');
EOF

# Remove headers and carriage returns
sed -i '/^query_text/d' "$SQL_FILE"
sed -i 's/\r//g' "$SQL_FILE"

echo "SQL queries have been saved to $SQL_FILE."
