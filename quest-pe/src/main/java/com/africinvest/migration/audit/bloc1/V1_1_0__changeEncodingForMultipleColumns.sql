DROP PROCEDURE IF EXISTS changeCollationToUtf8mb4_0900_ai_ci;

SET @dbname = DATABASE();

CREATE PROCEDURE changeCollationToUtf8mb4_0900_ai_ci(IN db VARCHAR(255))
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE tableName VARCHAR(255);
    DECLARE columnName VARCHAR(255);
    DECLARE columnType VARCHAR(255);

    -- Declare the cursor to select all columns with collation utf8mb4_unicode_ci
    DECLARE columnNameCursor CURSOR FOR
SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = db
  AND COLLATION_NAME = 'utf8mb4_unicode_ci';

-- Declare the CONTINUE HANDLER for NOT FOUND
DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;

    -- Open the cursor to begin the iteration
OPEN columnNameCursor;

-- Loop through all the columns
loop_columns: LOOP
        FETCH columnNameCursor INTO tableName, columnName, columnType;

        -- Exit the loop if no more columns are found
        IF done THEN
            LEAVE loop_columns;
END IF;

        -- Prepare dynamic SQL to alter the column's collation
        SET @sql = CONCAT('ALTER TABLE ', db, '.', tableName,
                          ' MODIFY COLUMN ', columnName, ' ', columnType,
                          ' CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci');

        -- Prepare and execute the dynamic SQL statement
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

END LOOP;

    -- Close the cursor after the loop finishes
CLOSE columnNameCursor;

END;

call changeCollationToUtf8mb4_0900_ai_ci(@dbname);
