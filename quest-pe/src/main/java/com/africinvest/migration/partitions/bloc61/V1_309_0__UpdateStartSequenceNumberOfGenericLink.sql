DROP PROCEDURE IF EXISTS UpdateStartSequenceNumberOfGenericLink;
DELIMITER //

CREATE PROCEDURE UpdateStartSequenceNumberOfGenericLink()
BEGIN
    DECLARE last_index BIGINT;

    -- Retrieve the maximum id from DynamicLink
SELECT MAX(id)
INTO last_index
FROM DynamicLink;

-- Update GenericDynamicLinkSequence with the retrieved last_index
UPDATE GenericDynamicLinkSequence
SET next_val = last_index + 2;
END //

DELIMITER ;

CALL UpdateStartSequenceNumberOfGenericLink();
DROP PROCEDURE IF EXISTS UpdateStartSequenceNumberOfGenericLink;