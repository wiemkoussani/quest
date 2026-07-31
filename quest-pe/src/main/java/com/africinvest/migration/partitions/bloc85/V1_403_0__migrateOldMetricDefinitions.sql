SET @dbname = DATABASE();

DROP PROCEDURE IF EXISTS migrateOldMetricDefinitions;

CREATE PROCEDURE migrateOldMetricDefinitions()
BEGIN
    DECLARE metric_id BIGINT;
    DECLARE definition VARCHAR(7000);
    DECLARE language_col VARCHAR(255);
    DECLARE done INT DEFAULT 0;
    DECLARE new_metric_definition_id BIGINT;



-- Declare cursor for fetching data
DECLARE cursor_item CURSOR FOR
SELECT mt.metric_id, mt.definition, mt.language
FROM metric_id_associated_template AS mt;

-- Declare handler for cursor end
DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = 1;

OPEN cursor_item;

item_loop: LOOP
        FETCH cursor_item INTO metric_id, definition, language_col;

        IF done = 1 THEN
            LEAVE item_loop;
END IF;

-- Insert into MetricDefinition
INSERT INTO MetricDefinition (definition, language)
VALUES (definition, language_col);

-- Get the last inserted MetricDefinition ID
SET new_metric_definition_id = LAST_INSERT_ID();

-- Insert into the association table
INSERT INTO Metric_MetricDefinition (Metric_id, definitions_id)
VALUES (metric_id, new_metric_definition_id);

END LOOP;

CLOSE cursor_item;
END;

SET @column_exists = (SELECT COUNT(*)
                      FROM information_schema.COLUMNS
                      WHERE TABLE_SCHEMA = @dbname
                      AND TABLE_NAME = 'metric_id_associated_template');

SET @sql = IF(@column_exists > 0, 'CALL migrateOldMetricDefinitions();', 'SELECT "Table does not exists"');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;


