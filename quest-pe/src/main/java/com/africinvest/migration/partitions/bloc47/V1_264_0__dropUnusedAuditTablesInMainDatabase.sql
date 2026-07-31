-- Drop the existing procedure if it exists
DROP PROCEDURE IF EXISTS DropAuditTables;

DELIMITER //
-- Create the procedure
CREATE PROCEDURE DropAuditTables()
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE command VARCHAR(255);
    DECLARE drop_cursor CURSOR FOR SELECT CONCAT('DROP TABLE `', table_name, '`;') FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name LIKE '%_AUD';
DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;

    CREATE TEMPORARY TABLE IF NOT EXISTS tmp_drop_commands (query VARCHAR(255));
OPEN drop_cursor;
read_loop: LOOP
        FETCH drop_cursor INTO command;
        IF done THEN
            LEAVE read_loop;
END IF;
        SET @s = command;
PREPARE stmt FROM @s;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
END LOOP;
CLOSE drop_cursor;
DROP TEMPORARY TABLE IF EXISTS tmp_drop_commands;
END;

//
DELIMITER ;

-- Execute the newly created procedure
CALL DropAuditTables();

-- Drop the procedure after use
DROP PROCEDURE IF EXISTS DropAuditTables;