BEGIN;

-- Delete attached files (ElementCollection table)
DELETE FROM ai_message_attached_files
WHERE ai_message_id IN (
    SELECT m.id
    FROM ai_message m
             JOIN ai_conversation c ON c.id = m.conversation_id
    WHERE c.conversationMode IS NULL
);

-- Delete messages
DELETE FROM ai_message
WHERE conversation_id IN (
    SELECT id
    FROM ai_conversation
    WHERE conversationMode IS NULL
);

-- Delete conversations
DELETE FROM ai_conversation
WHERE conversationMode IS NULL;

COMMIT;