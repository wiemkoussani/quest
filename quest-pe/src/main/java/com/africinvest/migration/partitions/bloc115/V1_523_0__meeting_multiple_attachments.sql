CREATE TABLE IF NOT EXISTS meeting_attachment (
    meeting_id    BIGINT NOT NULL,
    attachment_id BIGINT NOT NULL,
    PRIMARY KEY (meeting_id, attachment_id),
    FOREIGN KEY (meeting_id)    REFERENCES meeting(id),
    FOREIGN KEY (attachment_id) REFERENCES document(id)
);

INSERT IGNORE INTO meeting_attachment (meeting_id, attachment_id)
SELECT id, attachment_id
FROM meeting
WHERE attachment_id IS NOT NULL;

UPDATE meeting
SET attachment_id = NULL
WHERE attachment_id IS NOT NULL;

SET @fk_name := (
    SELECT CONSTRAINT_NAME
    FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'meeting'
      AND COLUMN_NAME = 'attachment_id'
      AND REFERENCED_TABLE_NAME IS NOT NULL
    LIMIT 1
);

SET @sql := IF(
    @fk_name IS NOT NULL,
    CONCAT('ALTER TABLE meeting DROP FOREIGN KEY ', @fk_name),
    'SELECT 1'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;