INSERT INTO CommitteeMember (id)
SELECT -1
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1
    FROM CommitteeMember
    WHERE id = -1
);
