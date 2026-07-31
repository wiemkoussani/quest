SET @dbname = DATABASE();

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @dbname
      AND TABLE_NAME = 'fund_cashflow'
      AND COLUMN_NAME = 'forexRateICToCCFixedManually'
);

SET @sql = IF(
        @column_exists > 0,
        'ALTER TABLE fund_cashflow DROP COLUMN forexRateICToCCFixedManually',
        'SELECT 1'
           );

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @dbname
      AND TABLE_NAME = 'fund_cashflow'
      AND COLUMN_NAME = 'forexRateICToFCFixedManually'
);

SET @sql = IF(
        @column_exists > 0,
        'ALTER TABLE fund_cashflow DROP COLUMN forexRateICToFCFixedManually',
        'SELECT 1'
           );

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;