
DROP PROCEDURE IF EXISTS InsertIntoMessageMentionedMembers;

DELIMITER //

CREATE PROCEDURE InsertIntoMessageMentionedMembers()
BEGIN
    DECLARE table_size INT;

SELECT COUNT(*) INTO table_size FROM Message_MentionedMembers;

IF table_size = 0 THEN
        INSERT INTO Message_MentionedMembers (MESSAGE_ID, USER_ID)
SELECT mmu.MESSAGE_ID, member.id
FROM Message_MentionedUsers mmu
         JOIN member ON mmu.USER_ID = member.member_id AND member.member_type = 'AI_USER';
ELSE
        INSERT INTO Message_MentionedMembers (MESSAGE_ID, USER_ID)
SELECT mmu.MESSAGE_ID, member.id
FROM Message_MentionedUsers mmu
         JOIN member ON mmu.USER_ID = member.member_id AND member.member_type = 'AI_USER'
         LEFT JOIN Message_MentionedMembers mm ON mmu.MESSAGE_ID = mm.MESSAGE_ID AND member.id = mm.USER_ID
WHERE mm.MESSAGE_ID IS NULL AND mm.USER_ID IS NULL ;
END IF;
END //

DELIMITER ;

CALL InsertIntoMessageMentionedMembers();

