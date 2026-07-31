UPDATE ConversationMember cm
    JOIN member m ON cm.member_id = m.member_id
SET cm.new_member_id = m.id
WHERE m.member_type = 'AI_USER';


UPDATE Message message
    JOIN member m ON message.sender_id = m.member_id
SET message.new_member_id = m.id
WHERE m.member_type = 'AI_USER';

UPDATE ConversationLeftMember clm
    JOIN member m ON clm.member_id = m.member_id
SET clm.new_member_id = m.id
WHERE m.member_type = 'AI_USER';

