UPDATE Message_reactions mr
    JOIN member m ON mr.user_id = m.member_id
    SET mr.member_id = m.id
WHERE m.member_type = 'AI_USER';
