DROP PROCEDURE IF EXISTS insert_password_policy_if_not_exists;

DELIMITER //
CREATE PROCEDURE insert_password_policy_if_not_exists()
BEGIN
    DECLARE record_exists INT;
SELECT COUNT(*) INTO record_exists FROM PasswordPolicySettings WHERE id = 1;

IF record_exists = 0 THEN
        INSERT INTO PasswordPolicySettings  VALUES (1, false, false, 100, 5, 10, 60, 5, false, false, false, false, false, false);
END IF;
END//


DELIMITER ;
CALL insert_password_policy_if_not_exists();