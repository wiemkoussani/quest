
DROP PROCEDURE IF EXISTS addNewPrimaryKeyForConversationMember;
DELIMITER //

CREATE PROCEDURE addNewPrimaryKeyForConversationMember()
BEGIN
    DECLARE index_name VARCHAR(64);


SELECT CONSTRAINT_NAME
INTO index_name
FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'ConversationMember'
  AND CONSTRAINT_TYPE = 'PRIMARY KEY'
    LIMIT 1;

IF index_name IS NOT NULL THEN
        SET @query = CONCAT('ALTER TABLE ConversationMember DROP PRIMARY KEY');
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
END IF;
    SET @query = 'ALTER TABLE ConversationMember MODIFY conversation_id BIGINT NULL';
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

    SET @query = 'ALTER TABLE ConversationMember MODIFY member_id BIGINT NULL';
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

    SET @query = 'ALTER TABLE ConversationMember ADD PRIMARY KEY (conversation_id, new_member_id)';
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
END //

DELIMITER ;

CALL addNewPrimaryKeyForConversationMember();
