SET @column_exists = (SELECT COUNT(*)
                      FROM information_schema.COLUMNS
                      WHERE TABLE_SCHEMA = @dbname
                      AND TABLE_NAME = 'ai_users'
                      AND COLUMN_NAME = 'lockScreenInactivityMinutes');

SET @sql = IF(@column_exists > 0, 'ALTER TABLE ai_users DROP COLUMN lockScreenInactivityMinutes', 'SELECT "Column does not exist in ai_users table"');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;