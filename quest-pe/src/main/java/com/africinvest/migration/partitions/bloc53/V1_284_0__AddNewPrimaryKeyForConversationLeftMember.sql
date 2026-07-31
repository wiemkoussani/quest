
DROP PROCEDURE IF EXISTS addNewPrimaryKeyForConversationLeftMember;
DELIMITER //

CREATE PROCEDURE addNewPrimaryKeyForConversationLeftMember()
BEGIN
    DECLARE index_name VARCHAR(64);


SELECT CONSTRAINT_NAME
INTO index_name
FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'ConversationLeftMember'
  AND CONSTRAINT_TYPE = 'PRIMARY KEY'
    LIMIT 1;

IF index_name IS NOT NULL THEN
        SET @query = CONCAT('ALTER TABLE ConversationLeftMember DROP PRIMARY KEY');
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
END IF;
    SET @query = 'ALTER TABLE ConversationLeftMember MODIFY conversationId BIGINT NULL';
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @query = 'ALTER TABLE ConversationLeftMember MODIFY member_id BIGINT NULL';
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
    SET @query = 'ALTER TABLE ConversationLeftMember ADD PRIMARY KEY (conversationId, new_member_id)';
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
END //

DELIMITER ;

CALL addNewPrimaryKeyForConversationLeftMember();
