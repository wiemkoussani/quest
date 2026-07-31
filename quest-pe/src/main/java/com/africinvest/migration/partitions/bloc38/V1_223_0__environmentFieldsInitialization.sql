DROP PROCEDURE IF EXISTS InsertIntoEnvironmentFields;

DELIMITER //
CREATE PROCEDURE InsertIntoEnvironmentFields()
BEGIN
    DECLARE tablename VARCHAR(255);
    DECLARE dbname VARCHAR(255);
    DECLARE count INT;

    SET tablename = 'EnvironmentFields';
    SET dbname = DATABASE();
    SET count = 0;

SELECT COUNT(*) INTO count
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_NAME = tablename
  AND TABLE_SCHEMA = dbname;

IF count >= 1 THEN
        IF NOT EXISTS (select 1 from EnvironmentFields where environment='ERP') then INSERT INTO EnvironmentFields  VALUES (null,'ERP') ;END IF;
        IF NOT EXISTS (select 1 from EnvironmentFields where environment='COMPANY') then INSERT INTO EnvironmentFields  VALUES (null,'COMPANY');END IF;
--         IF NOT EXISTS (select 1 from EnvironmentFields where environment='INVESTOR') then INSERT INTO EnvironmentFields VALUES (null,'INVESTOR');END IF;
END IF;
END//

DELIMITER ;
CALL InsertIntoEnvironmentFields();
