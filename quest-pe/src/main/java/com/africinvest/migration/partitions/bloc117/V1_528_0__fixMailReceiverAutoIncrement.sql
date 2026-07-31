-- Get the FK name dynamically (works on any environment)
SET @fk_name = (
    SELECT CONSTRAINT_NAME
    FROM information_schema.REFERENTIAL_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE()
      AND REFERENCED_TABLE_NAME = 'mail_receiver'
    LIMIT 1
);

-- Get the table name that has this FK
SET @fk_table = (
    SELECT TABLE_NAME
    FROM information_schema.REFERENTIAL_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE()
      AND CONSTRAINT_NAME = @fk_name
);

-- Drop FK if exists
SET @drop_fk = IFNULL(
    IF(@fk_name IS NOT NULL,
        CONCAT('ALTER TABLE `', @fk_table, '` DROP FOREIGN KEY `', @fk_name, '`'),
        NULL
    ),
    'SELECT 1'
);
PREPARE stmt FROM @drop_fk; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Modify mail_receiver.id
ALTER TABLE mail_receiver MODIFY COLUMN id BIGINT AUTO_INCREMENT;

-- Get the column name in the referencing table
SET @fk_column = (
    SELECT COLUMN_NAME
    FROM information_schema.KEY_COLUMN_USAGE
    WHERE CONSTRAINT_NAME = @fk_name
      AND TABLE_SCHEMA = DATABASE()
    LIMIT 1
);

-- Update referencing column
SET @alter_col = IFNULL(
    IF(@fk_table IS NOT NULL AND @fk_column IS NOT NULL,
        CONCAT('ALTER TABLE `', @fk_table, '` MODIFY COLUMN `', @fk_column, '` BIGINT'),
        NULL
    ),
    'SELECT 1'
);
PREPARE stmt FROM @alter_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Recreate FK
SET @recreate_fk = IFNULL(
    IF(@fk_name IS NOT NULL AND @fk_table IS NOT NULL AND @fk_column IS NOT NULL,
        CONCAT('ALTER TABLE `', @fk_table, '` ADD CONSTRAINT `', @fk_name,
               '` FOREIGN KEY (`', @fk_column, '`) REFERENCES `mail_receiver`(`id`)'),
        NULL
    ),
    'SELECT 1'
);
PREPARE stmt FROM @recreate_fk; EXECUTE stmt; DEALLOCATE PREPARE stmt;