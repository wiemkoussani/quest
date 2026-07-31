DROP PROCEDURE IF EXISTS deleteUniqueConstraintForEntityScopeColumn;
DELIMITER //

CREATE PROCEDURE deleteUniqueConstraintForEntityScopeColumn()
BEGIN
    DECLARE index_name VARCHAR(64);

SELECT CONSTRAINT_NAME
INTO index_name
FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'CustomForm'
  AND CONSTRAINT_TYPE = 'UNIQUE'
LIMIT 1;

IF index_name IS NOT NULL THEN
        SET @query = CONCAT('ALTER TABLE CustomForm DROP INDEX ', index_name);
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
END IF;
END //

DELIMITER ;

CALL deleteUniqueConstraintForEntityScopeColumn();
