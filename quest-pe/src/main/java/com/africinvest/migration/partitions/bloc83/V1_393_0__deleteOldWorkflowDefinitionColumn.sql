SET @tablename = 'WorkflowDefinition';
SET @columnname = 'COMPANY_STATUS_DEFINITION_ID';
SET @dbname = DATABASE();


SET @fk_name = '';

SELECT CONSTRAINT_NAME
into @fk_name
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE REFERENCED_TABLE_SCHEMA = DATABASE() and TABLE_NAME = @tablename and COLUMN_NAME = @columnname;


SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
    WHERE
      (TABLE_NAME = @tablename)
      AND (REFERENCED_TABLE_SCHEMA = @dbname)
      AND (COLUMN_NAME = @columnname)
  ) > 0,
  CONCAT("ALTER TABLE ", @tablename, " drop foreign key ", @fk_name,";"),
  "SELECT 1"
));


prepare stmt from @preparedStatement;
execute stmt;
deallocate prepare stmt;

SET @dropTable = (SELECT IF(
  (
   SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE
     (TABLE_NAME = @tablename)
     AND (TABLE_SCHEMA = @dbname)
     AND (COLUMN_NAME = @columnname)
  ) > 0,
  CONCAT("ALTER TABLE ", @tablename, " drop column ", @columnname,";"),
  "SELECT 1"
));

prepare stmt from @dropTable;
execute stmt;
deallocate prepare stmt;




