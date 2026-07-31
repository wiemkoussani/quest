SET @dbname = DATABASE();
drop procedure if exists deleteInvestorForeignKeys;
CREATE PROCEDURE deleteInvestorForeignKeys(IN dbname VARCHAR(1000))
BEGIN
DECLARE done INT DEFAULT FALSE;
DECLARE fk_name VARCHAR(1000);
DECLARE tablename VARCHAR(1000);

DECLARE cursor_item CURSOR FOR SELECT CONSTRAINT_NAME,TABLE_NAME
                               FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
                               where TABLE_SCHEMA=dbname and REFERENCED_TABLE_NAME="Investor";
DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
OPEN cursor_item;
item_loop: LOOP
FETCH cursor_item INTO fk_name, tablename;
    IF done THEN
        LEAVE item_loop;
    END IF;
    SET @sqlv = CONCAT("ALTER TABLE ", tablename, " drop foreign key ", fk_name, ";");
    PREPARE stmt FROM @sqlv;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;

END LOOP;
CLOSE cursor_item;
END ;





call deleteInvestorForeignKeys(@dbname);