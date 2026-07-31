SET @dbname = DATABASE();

SET @column_exists = (SELECT COUNT(*)
                      FROM information_schema.COLUMNS
                      WHERE TABLE_SCHEMA = @dbname
                      AND TABLE_NAME = 'DeliverableTaskInstance'
                      AND COLUMN_NAME = 'rejected');

SET @sql = IF(@column_exists > 0, 'ALTER TABLE DeliverableTaskInstance DROP COLUMN rejected', 'SELECT "Column does not exist in DeliverableTaskInstance table "');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

    SET @column_exists = (SELECT COUNT(*)
                      FROM information_schema.COLUMNS
                      WHERE TABLE_SCHEMA = @dbname
                      AND TABLE_NAME = 'DeliverableTaskInstanceValidation'
                      AND COLUMN_NAME = 'rejected');

SET @sql = IF(@column_exists > 0, 'ALTER TABLE DeliverableTaskInstanceValidation DROP COLUMN rejected', 'SELECT "Column does not exist in DeliverableTaskInstanceValidation table"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

    SET @column_exists = (SELECT COUNT(*)
                      FROM information_schema.COLUMNS
                      WHERE TABLE_SCHEMA = @dbname
                      AND TABLE_NAME = 'DeliverableTaskDispatch'
                      AND COLUMN_NAME = 'rejected');

SET @sql = IF(@column_exists > 0, 'ALTER TABLE DeliverableTaskDispatch DROP COLUMN rejected', 'SELECT "Column does not exist in DeliverableTaskDispatch table"');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
