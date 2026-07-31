DROP PROCEDURE IF EXISTS add_column_if_not_exists;

DELIMITER $$
CREATE PROCEDURE add_column_if_not_exists()
BEGIN
    IF NOT EXISTS (
        SELECT * FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'password_policy_settings_AUD'
          AND COLUMN_NAME = 'enableTwoFA'
    ) THEN
        ALTER TABLE password_policy_settings_AUD
        ADD COLUMN enableTwoFA tinyint(1) NULL;
    END IF;
END$$
DELIMITER ;

CALL add_column_if_not_exists();
DROP PROCEDURE add_column_if_not_exists;