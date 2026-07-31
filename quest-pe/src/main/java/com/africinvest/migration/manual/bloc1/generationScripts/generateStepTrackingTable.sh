#!/bin/bash
set -e

if [ "$#" -ne 7 ]; then
    echo "Usage: $0  <database_name> <table_name> <working_directory>"
    exit 1
fi

DATABASE_NAME=$(echo "$3" | tr -d '\r')
TABLE_NAME=$(echo "$6" | tr -d '\r')
WORK_DIR=$(echo "$7" | tr -d '\r')

SQL_FILE="${WORK_DIR}/bloc1/migration/${DATABASE_NAME}_script.sql"

mkdir -p "$(dirname "$SQL_FILE")"

echo "Generating executable SQL script..."

cat << EOF > "$SQL_FILE"

USE ${DATABASE_NAME};

DROP TABLE IF EXISTS ${TABLE_NAME};

CREATE TABLE ${TABLE_NAME} (
                                   id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                   step_name VARCHAR(255) NOT NULL UNIQUE,
                                   status BOOLEAN NOT NULL DEFAULT FALSE,
                                   migrated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO ${TABLE_NAME} (step_name) VALUES ('self dedicated tables renaming migration');
INSERT INTO ${TABLE_NAME} (step_name) VALUES ('self dedicated columns renaming migration');
EOF

