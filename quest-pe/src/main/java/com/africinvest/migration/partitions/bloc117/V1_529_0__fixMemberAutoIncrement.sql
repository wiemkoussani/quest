-- Drop FK
SET @fk = (
    SELECT tc.CONSTRAINT_NAME
    FROM information_schema.TABLE_CONSTRAINTS tc
    JOIN information_schema.KEY_COLUMN_USAGE kcu
        ON tc.CONSTRAINT_NAME = kcu.CONSTRAINT_NAME
        AND tc.TABLE_SCHEMA = kcu.TABLE_SCHEMA
        AND tc.TABLE_NAME = kcu.TABLE_NAME
    WHERE tc.CONSTRAINT_TYPE = 'FOREIGN KEY'
        AND tc.TABLE_SCHEMA = DATABASE()
        AND kcu.REFERENCED_TABLE_NAME = 'member'
        AND kcu.REFERENCED_COLUMN_NAME = 'id'
    LIMIT 1
);
SET @fk_table = (SELECT TABLE_NAME FROM information_schema.TABLE_CONSTRAINTS
                 WHERE CONSTRAINT_NAME = @fk AND TABLE_SCHEMA = DATABASE());
SET @drop = IFNULL(IF(@fk IS NOT NULL,
    CONCAT('ALTER TABLE `', @fk_table, '` DROP FOREIGN KEY `', @fk, '`'), NULL), 'SELECT 1');
PREPARE stmt FROM @drop; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Drop FK 2
SET @fk = (
    SELECT tc.CONSTRAINT_NAME
    FROM information_schema.TABLE_CONSTRAINTS tc
    JOIN information_schema.KEY_COLUMN_USAGE kcu
        ON tc.CONSTRAINT_NAME = kcu.CONSTRAINT_NAME
        AND tc.TABLE_SCHEMA = kcu.TABLE_SCHEMA
        AND tc.TABLE_NAME = kcu.TABLE_NAME
    WHERE tc.CONSTRAINT_TYPE = 'FOREIGN KEY'
        AND tc.TABLE_SCHEMA = DATABASE()
        AND kcu.REFERENCED_TABLE_NAME = 'member'
        AND kcu.REFERENCED_COLUMN_NAME = 'id'
    LIMIT 1
);
SET @fk_table = (SELECT TABLE_NAME FROM information_schema.TABLE_CONSTRAINTS
                 WHERE CONSTRAINT_NAME = @fk AND TABLE_SCHEMA = DATABASE());
SET @drop = IFNULL(IF(@fk IS NOT NULL,
    CONCAT('ALTER TABLE `', @fk_table, '` DROP FOREIGN KEY `', @fk, '`'), NULL), 'SELECT 1');
PREPARE stmt FROM @drop; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Drop FK 3
SET @fk = (
    SELECT tc.CONSTRAINT_NAME
    FROM information_schema.TABLE_CONSTRAINTS tc
    JOIN information_schema.KEY_COLUMN_USAGE kcu
        ON tc.CONSTRAINT_NAME = kcu.CONSTRAINT_NAME
        AND tc.TABLE_SCHEMA = kcu.TABLE_SCHEMA
        AND tc.TABLE_NAME = kcu.TABLE_NAME
    WHERE tc.CONSTRAINT_TYPE = 'FOREIGN KEY'
        AND tc.TABLE_SCHEMA = DATABASE()
        AND kcu.REFERENCED_TABLE_NAME = 'member'
        AND kcu.REFERENCED_COLUMN_NAME = 'id'
    LIMIT 1
);
SET @fk_table = (SELECT TABLE_NAME FROM information_schema.TABLE_CONSTRAINTS
                 WHERE CONSTRAINT_NAME = @fk AND TABLE_SCHEMA = DATABASE());
SET @drop = IFNULL(IF(@fk IS NOT NULL,
    CONCAT('ALTER TABLE `', @fk_table, '` DROP FOREIGN KEY `', @fk, '`'), NULL), 'SELECT 1');
PREPARE stmt FROM @drop; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Drop FK 4
SET @fk = (
    SELECT tc.CONSTRAINT_NAME
    FROM information_schema.TABLE_CONSTRAINTS tc
    JOIN information_schema.KEY_COLUMN_USAGE kcu
        ON tc.CONSTRAINT_NAME = kcu.CONSTRAINT_NAME
        AND tc.TABLE_SCHEMA = kcu.TABLE_SCHEMA
        AND tc.TABLE_NAME = kcu.TABLE_NAME
    WHERE tc.CONSTRAINT_TYPE = 'FOREIGN KEY'
        AND tc.TABLE_SCHEMA = DATABASE()
        AND kcu.REFERENCED_TABLE_NAME = 'member'
        AND kcu.REFERENCED_COLUMN_NAME = 'id'
    LIMIT 1
);
SET @fk_table = (SELECT TABLE_NAME FROM information_schema.TABLE_CONSTRAINTS
                 WHERE CONSTRAINT_NAME = @fk AND TABLE_SCHEMA = DATABASE());
SET @drop = IFNULL(IF(@fk IS NOT NULL,
    CONCAT('ALTER TABLE `', @fk_table, '` DROP FOREIGN KEY `', @fk, '`'), NULL), 'SELECT 1');
PREPARE stmt FROM @drop; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Drop FK 5
SET @fk = (
    SELECT tc.CONSTRAINT_NAME
    FROM information_schema.TABLE_CONSTRAINTS tc
    JOIN information_schema.KEY_COLUMN_USAGE kcu
        ON tc.CONSTRAINT_NAME = kcu.CONSTRAINT_NAME
        AND tc.TABLE_SCHEMA = kcu.TABLE_SCHEMA
        AND tc.TABLE_NAME = kcu.TABLE_NAME
    WHERE tc.CONSTRAINT_TYPE = 'FOREIGN KEY'
        AND tc.TABLE_SCHEMA = DATABASE()
        AND kcu.REFERENCED_TABLE_NAME = 'member'
        AND kcu.REFERENCED_COLUMN_NAME = 'id'
    LIMIT 1
);
SET @fk_table = (SELECT TABLE_NAME FROM information_schema.TABLE_CONSTRAINTS
                 WHERE CONSTRAINT_NAME = @fk AND TABLE_SCHEMA = DATABASE());
SET @drop = IFNULL(IF(@fk IS NOT NULL,
    CONCAT('ALTER TABLE `', @fk_table, '` DROP FOREIGN KEY `', @fk, '`'), NULL), 'SELECT 1');
PREPARE stmt FROM @drop; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Drop FK 6
SET @fk = (
    SELECT tc.CONSTRAINT_NAME
    FROM information_schema.TABLE_CONSTRAINTS tc
    JOIN information_schema.KEY_COLUMN_USAGE kcu
        ON tc.CONSTRAINT_NAME = kcu.CONSTRAINT_NAME
        AND tc.TABLE_SCHEMA = kcu.TABLE_SCHEMA
        AND tc.TABLE_NAME = kcu.TABLE_NAME
    WHERE tc.CONSTRAINT_TYPE = 'FOREIGN KEY'
        AND tc.TABLE_SCHEMA = DATABASE()
        AND kcu.REFERENCED_TABLE_NAME = 'member'
        AND kcu.REFERENCED_COLUMN_NAME = 'id'
    LIMIT 1
);
SET @fk_table = (SELECT TABLE_NAME FROM information_schema.TABLE_CONSTRAINTS
                 WHERE CONSTRAINT_NAME = @fk AND TABLE_SCHEMA = DATABASE());
SET @drop = IFNULL(IF(@fk IS NOT NULL,
    CONCAT('ALTER TABLE `', @fk_table, '` DROP FOREIGN KEY `', @fk, '`'), NULL), 'SELECT 1');
PREPARE stmt FROM @drop; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Drop FK 7
SET @fk = (
    SELECT tc.CONSTRAINT_NAME
    FROM information_schema.TABLE_CONSTRAINTS tc
    JOIN information_schema.KEY_COLUMN_USAGE kcu
        ON tc.CONSTRAINT_NAME = kcu.CONSTRAINT_NAME
        AND tc.TABLE_SCHEMA = kcu.TABLE_SCHEMA
        AND tc.TABLE_NAME = kcu.TABLE_NAME
    WHERE tc.CONSTRAINT_TYPE = 'FOREIGN KEY'
        AND tc.TABLE_SCHEMA = DATABASE()
        AND kcu.REFERENCED_TABLE_NAME = 'member'
        AND kcu.REFERENCED_COLUMN_NAME = 'id'
    LIMIT 1
);
SET @fk_table = (SELECT TABLE_NAME FROM information_schema.TABLE_CONSTRAINTS
                 WHERE CONSTRAINT_NAME = @fk AND TABLE_SCHEMA = DATABASE());
SET @drop = IFNULL(IF(@fk IS NOT NULL,
    CONCAT('ALTER TABLE `', @fk_table, '` DROP FOREIGN KEY `', @fk, '`'), NULL), 'SELECT 1');
PREPARE stmt FROM @drop; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Drop FK 8
SET @fk = (
    SELECT tc.CONSTRAINT_NAME
    FROM information_schema.TABLE_CONSTRAINTS tc
    JOIN information_schema.KEY_COLUMN_USAGE kcu
        ON tc.CONSTRAINT_NAME = kcu.CONSTRAINT_NAME
        AND tc.TABLE_SCHEMA = kcu.TABLE_SCHEMA
        AND tc.TABLE_NAME = kcu.TABLE_NAME
    WHERE tc.CONSTRAINT_TYPE = 'FOREIGN KEY'
        AND tc.TABLE_SCHEMA = DATABASE()
        AND kcu.REFERENCED_TABLE_NAME = 'member'
        AND kcu.REFERENCED_COLUMN_NAME = 'id'
    LIMIT 1
);
SET @fk_table = (SELECT TABLE_NAME FROM information_schema.TABLE_CONSTRAINTS
                 WHERE CONSTRAINT_NAME = @fk AND TABLE_SCHEMA = DATABASE());
SET @drop = IFNULL(IF(@fk IS NOT NULL,
    CONCAT('ALTER TABLE `', @fk_table, '` DROP FOREIGN KEY `', @fk, '`'), NULL), 'SELECT 1');
PREPARE stmt FROM @drop; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Modify member.id to BIGINT AUTO_INCREMENT
ALTER TABLE member MODIFY COLUMN id BIGINT AUTO_INCREMENT;

-- Update referencing columns
SET @col1_table = (SELECT DISTINCT TABLE_NAME FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE()
                   AND COLUMN_NAME IN (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
                                        WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE())
                   LIMIT 0,1);
SET @col1_name = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
                  WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = @col1_table LIMIT 0,1);
SET @alter1 = IFNULL(IF(@col1_table IS NOT NULL,
    CONCAT('ALTER TABLE `', @col1_table, '` MODIFY COLUMN `', @col1_name, '` BIGINT'), NULL), 'SELECT 1');
PREPARE stmt FROM @alter1; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- [Continue for columns 2-6 with same pattern]
SET @col2_table = (SELECT DISTINCT TABLE_NAME FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE()
                   AND COLUMN_NAME IN (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
                                        WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE())
                   LIMIT 1,1);
SET @col2_name = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
                  WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = @col2_table LIMIT 0,1);
SET @alter2 = IFNULL(IF(@col2_table IS NOT NULL,
    CONCAT('ALTER TABLE `', @col2_table, '` MODIFY COLUMN `', @col2_name, '` BIGINT'), NULL), 'SELECT 1');
PREPARE stmt FROM @alter2; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col3_table = (SELECT DISTINCT TABLE_NAME FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE()
                   AND COLUMN_NAME IN (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
                                        WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE())
                   LIMIT 2,1);
SET @col3_name = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
                  WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = @col3_table LIMIT 0,1);
SET @alter3 = IFNULL(IF(@col3_table IS NOT NULL,
    CONCAT('ALTER TABLE `', @col3_table, '` MODIFY COLUMN `', @col3_name, '` BIGINT'), NULL), 'SELECT 1');
PREPARE stmt FROM @alter3; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col4_table = (SELECT DISTINCT TABLE_NAME FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE()
                   AND COLUMN_NAME IN (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
                                        WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE())
                   LIMIT 3,1);
SET @col4_name = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
                  WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = @col4_table LIMIT 0,1);
SET @alter4 = IFNULL(IF(@col4_table IS NOT NULL,
    CONCAT('ALTER TABLE `', @col4_table, '` MODIFY COLUMN `', @col4_name, '` BIGINT'), NULL), 'SELECT 1');
PREPARE stmt FROM @alter4; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col5_table = (SELECT DISTINCT TABLE_NAME FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE()
                   AND COLUMN_NAME IN (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
                                        WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE())
                   LIMIT 4,1);
SET @col5_name = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
                  WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = @col5_table LIMIT 0,1);
SET @alter5 = IFNULL(IF(@col5_table IS NOT NULL,
    CONCAT('ALTER TABLE `', @col5_table, '` MODIFY COLUMN `', @col5_name, '` BIGINT'), NULL), 'SELECT 1');
PREPARE stmt FROM @alter5; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col6_table = (SELECT DISTINCT TABLE_NAME FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE()
                   AND COLUMN_NAME IN (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
                                        WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE())
                   LIMIT 5,1);
SET @col6_name = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
                  WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = @col6_table LIMIT 0,1);
SET @alter6 = IFNULL(IF(@col6_table IS NOT NULL,
    CONCAT('ALTER TABLE `', @col6_table, '` MODIFY COLUMN `', @col6_name, '` BIGINT'), NULL), 'SELECT 1');
PREPARE stmt FROM @alter6; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Recreate FKs (same FK names will be used)
SET @fk1 = (SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE
            WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE()
            AND TABLE_NAME = @col1_table LIMIT 0,1);
SET @recreate1 = IFNULL(IF(@fk1 IS NOT NULL,
    CONCAT('ALTER TABLE `', @col1_table, '` ADD CONSTRAINT `', @fk1,
           '` FOREIGN KEY (`', @col1_name, '`) REFERENCES `member`(`id`)'), NULL), 'SELECT 1');
PREPARE stmt FROM @recreate1; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @fk2 = (SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE
            WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE()
            AND TABLE_NAME = @col2_table LIMIT 0,1);
SET @recreate2 = IFNULL(IF(@fk2 IS NOT NULL,
    CONCAT('ALTER TABLE `', @col2_table, '` ADD CONSTRAINT `', @fk2,
           '` FOREIGN KEY (`', @col2_name, '`) REFERENCES `member`(`id`)'), NULL), 'SELECT 1');
PREPARE stmt FROM @recreate2; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @fk3 = (SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE
            WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE()
            AND TABLE_NAME = @col3_table LIMIT 0,1);
SET @recreate3 = IFNULL(IF(@fk3 IS NOT NULL,
    CONCAT('ALTER TABLE `', @col3_table, '` ADD CONSTRAINT `', @fk3,
           '` FOREIGN KEY (`', @col3_name, '`) REFERENCES `member`(`id`)'), NULL), 'SELECT 1');
PREPARE stmt FROM @recreate3; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @fk4 = (SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE
            WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE()
            AND TABLE_NAME = @col4_table LIMIT 0,1);
SET @recreate4 = IFNULL(IF(@fk4 IS NOT NULL,
    CONCAT('ALTER TABLE `', @col4_table, '` ADD CONSTRAINT `', @fk4,
           '` FOREIGN KEY (`', @col4_name, '`) REFERENCES `member`(`id`)'), NULL), 'SELECT 1');
PREPARE stmt FROM @recreate4; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @fk5 = (SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE
            WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE()
            AND TABLE_NAME = @col5_table LIMIT 0,1);
SET @recreate5 = IFNULL(IF(@fk5 IS NOT NULL,
    CONCAT('ALTER TABLE `', @col5_table, '` ADD CONSTRAINT `', @fk5,
           '` FOREIGN KEY (`', @col5_name, '`) REFERENCES `member`(`id`)'), NULL), 'SELECT 1');
PREPARE stmt FROM @recreate5; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @fk6 = (SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE
            WHERE REFERENCED_TABLE_NAME = 'member' AND TABLE_SCHEMA = DATABASE()
            AND TABLE_NAME = @col6_table LIMIT 0,1);
SET @recreate6 = IFNULL(IF(@fk6 IS NOT NULL,
    CONCAT('ALTER TABLE `', @col6_table, '` ADD CONSTRAINT `', @fk6,
           '` FOREIGN KEY (`', @col6_name, '`) REFERENCES `member`(`id`)'), NULL), 'SELECT 1');
PREPARE stmt FROM @recreate6; EXECUTE stmt; DEALLOCATE PREPARE stmt;