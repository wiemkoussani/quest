DROP PROCEDURE IF EXISTS deleteUniqueConstraintForUniqueIdentifierColumn;
DELIMITER //

CREATE PROCEDURE deleteUniqueConstraintForUniqueIdentifierColumn()
BEGIN
    DECLARE index_name VARCHAR(64);
    SELECT CONSTRAINT_NAME
    INTO index_name
    FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'CompanyOpportunity'
      AND COLUMN_NAME = 'uniqueIdentifier'
      AND CONSTRAINT_NAME LIKE 'UK%'
    LIMIT 1;

    IF index_name IS NOT NULL THEN
        SET @query = CONCAT('ALTER TABLE CompanyOpportunity DROP INDEX ', index_name);
        PREPARE stmt FROM @query;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END //

DELIMITER ;

CALL deleteUniqueConstraintForUniqueIdentifierColumn();
