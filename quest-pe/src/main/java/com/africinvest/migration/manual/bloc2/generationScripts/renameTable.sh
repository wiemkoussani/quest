#!/bin/bash

# Check number of arguments
if [ "$#" -ne 8 ]; then
    echo "Usage: $0 <host> <database_port> <database_name> <database_username> <database_password> <old_table_name> <new_table_name> <working_directory>"
    exit 1
fi

# Variables
HOST=$1
DB_PORT=$2
DATABASE_NAME=$3
DB_USER=$4
DB_PASSWORD=$5
OLD_TABLE_NAME=$6
NEW_TABLE_NAME=$(echo "$7" | tr -d '\r')
WORK_DIR=$8

SQL_FILE="${WORK_DIR}/bloc2/migration/${DATABASE_NAME}_script.sql"

# Inform user
echo " Generating and writing SQL queries to $SQL_FILE"

mysql -u "$DB_USER" -p"$DB_PASSWORD" -h "$HOST" -P "$DB_PORT" -D "$DATABASE_NAME" <<EOF >> "$SQL_FILE"
DELIMITER //

DROP PROCEDURE IF EXISTS RenameTableWithDependencies;

CREATE PROCEDURE RenameTableWithDependencies(
    IN p_database_name VARCHAR(255),
    IN p_old_table_name VARCHAR(255),
    IN p_new_table_name VARCHAR(255)
)
BEGIN
    DECLARE old_exists INT DEFAULT 0;
    DECLARE new_exists INT DEFAULT 0;

    -- Check if the new table name already exists
    SELECT COUNT(*) INTO new_exists
    FROM information_schema.tables
    WHERE table_schema = p_database_name
      AND BINARY table_name = BINARY p_new_table_name;

    IF new_exists > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'New table name already exists, exiting procedure';
    END IF;

    -- Check if the old table exists
    SELECT COUNT(*) INTO old_exists
    FROM information_schema.tables
    WHERE table_schema = p_database_name
      AND BINARY table_name = BINARY p_old_table_name;

    IF old_exists = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Old table does not exist, exiting procedure';
    END IF;

    SET SESSION group_concat_max_len = 1000000;

    -- Temp table for query queue
    CREATE TEMPORARY TABLE IF NOT EXISTS temp_query_queue (
        id INT AUTO_INCREMENT PRIMARY KEY,
        query_text TEXT
    );

    -- Temp table for foreign key constraints
    CREATE TEMPORARY TABLE temp_fk_constraints AS
    SELECT
        TABLE_NAME,
        CONSTRAINT_NAME,
        COUNT(*) AS column_count,
        GROUP_CONCAT(COLUMN_NAME ORDER BY ORDINAL_POSITION) AS COLUMN_NAMES,
        GROUP_CONCAT(REFERENCED_COLUMN_NAME ORDER BY ORDINAL_POSITION) AS REFERENCED_COLUMN_NAMES
    FROM information_schema.KEY_COLUMN_USAGE
    WHERE REFERENCED_TABLE_SCHEMA = p_database_name
      AND REFERENCED_TABLE_NAME = p_old_table_name
      AND CONSTRAINT_NAME IS NOT NULL
    GROUP BY TABLE_NAME, CONSTRAINT_NAME;

    -- Add update to nullify simple foreign keys
    INSERT INTO temp_query_queue (query_text)
    SELECT CONCAT(
        'UPDATE ', p_database_name, '.', TABLE_NAME, ' t ',
        'LEFT JOIN ', p_database_name, '.', p_old_table_name, ' ref ',
        'ON t.', COLUMN_NAMES, ' = ref.', REFERENCED_COLUMN_NAMES, ' ',
        'SET t.', COLUMN_NAMES, ' = NULL ',
        'WHERE ref.', REFERENCED_COLUMN_NAMES, ' IS NULL'
    )
    FROM temp_fk_constraints
    WHERE column_count = 1;

    -- Drop foreign key constraints
    INSERT INTO temp_query_queue (query_text)
    SELECT CONCAT(
        'ALTER TABLE ', p_database_name, '.', TABLE_NAME,
        ' DROP FOREIGN KEY ', CONSTRAINT_NAME
    )
    FROM temp_fk_constraints;

    -- Rename the table
    INSERT INTO temp_query_queue (query_text)
    VALUES (
        CONCAT('RENAME TABLE ', p_database_name, '.', p_old_table_name,
               ' TO ', p_database_name, '.', p_new_table_name)
    );

    -- Recreate foreign key constraints pointing to the new table
    INSERT INTO temp_query_queue (query_text)
    SELECT CONCAT(
        'ALTER TABLE ', p_database_name, '.', TABLE_NAME, ' ',
        'ADD CONSTRAINT ', CONSTRAINT_NAME, ' ',
        'FOREIGN KEY (', COLUMN_NAMES, ') ',
        'REFERENCES ', p_database_name, '.', p_new_table_name, ' (', REFERENCED_COLUMN_NAMES, ')'
    )
    FROM temp_fk_constraints;

    -- Output queries
    SELECT CONCAT(query_text, ';') AS query_text FROM temp_query_queue;

    -- Cleanup
    DROP TEMPORARY TABLE IF EXISTS temp_fk_constraints;
    DROP TEMPORARY TABLE IF EXISTS temp_query_queue;
END //

DELIMITER ;

-- Execute the procedure
CALL RenameTableWithDependencies('$DATABASE_NAME', '$OLD_TABLE_NAME', '$NEW_TABLE_NAME');
EOF

# Clean up SQL file
sed -i '/^query_text/d' "$SQL_FILE"
sed -i 's/\r//g' "$SQL_FILE"

echo " SQL queries have been saved to $SQL_FILE."
