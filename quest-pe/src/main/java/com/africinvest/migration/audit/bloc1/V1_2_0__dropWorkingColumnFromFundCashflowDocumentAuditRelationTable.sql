SET @dbname = DATABASE();

SET
@fk_name = (SELECT CONSTRAINT_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_NAME = 'FundCashflow_Document_AUD' AND COLUMN_NAME = 'workings_id' AND REFERENCED_COLUMN_NAME IS NOT NULL
    AND TABLE_SCHEMA = @dbname);

SET @sql = IF(@fk_name IS NOT NULL, CONCAT('ALTER TABLE FundCashflow_Document_AUD DROP FOREIGN KEY ', @fk_name),
    'SELECT "No foreign key found for workings_id in FundCashflow_Document_AUD";');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;


SET @column_exists = (SELECT COUNT(*)
                      FROM information_schema.COLUMNS
                      WHERE TABLE_SCHEMA = @dbname
                      AND TABLE_NAME = 'FundCashflow_Document_AUD'
                      AND COLUMN_NAME = 'workings_id');

SET @sql = IF(@column_exists > 0, 'ALTER TABLE FundCashflow_Document_AUD DROP COLUMN workings_id', 'SELECT "Column does not exist in FundCashflow_Document_AUD table "');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;


