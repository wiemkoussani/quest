
DROP PROCEDURE IF EXISTS InsertIntoMessageUpdatedMembers;

DELIMITER //

CREATE PROCEDURE InsertIntoMessageUpdatedMembers()
BEGIN
    DECLARE table_size INT;

SELECT COUNT(*) INTO table_size FROM Message_UpdatedMembers;

IF table_size = 0 THEN
        INSERT INTO Message_UpdatedMembers (MESSAGE_ID, USER_ID)
SELECT mum.MESSAGE_ID, member.id
FROM Message_UpdatedUsers mum
         JOIN member ON mum.USER_ID = member.member_id AND member.member_type = 'AI_USER';
ELSE
        INSERT INTO Message_UpdatedMembers (MESSAGE_ID, USER_ID)
SELECT mum.MESSAGE_ID, member.id
FROM Message_UpdatedUsers mum
         JOIN member ON mum.USER_ID = member.member_id AND member.member_type = 'AI_USER'
         LEFT JOIN Message_UpdatedMembers mu ON mum.MESSAGE_ID = mu.MESSAGE_ID AND member.id = mu.USER_ID
WHERE mu.MESSAGE_ID IS NULL AND mu.USER_ID IS NULL;
END IF;
END //

DELIMITER ;


CALL InsertIntoMessageUpdatedMembers();

