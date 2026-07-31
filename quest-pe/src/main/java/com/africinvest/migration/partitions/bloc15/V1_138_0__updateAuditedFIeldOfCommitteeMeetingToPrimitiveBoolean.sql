SET @columnExists = 0;
#get current database
SET @dbname = DATABASE();

#check if parent_field_id exists or not!
SELECT count(*)
into @columnExists
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_NAME = 'CommitteeMeeting'
  AND COLUMN_NAME = 'auditField'
  and TABLE_SCHEMA = @dbname;

#if yes then, migrate data
SET @migrationQuery = (SELECT IF(
                                          (@columnExists) > 0,
                                          CONCAT("update CommitteeMeeting set auditField= false where auditField is null;"),
                                          "SELECT 1"
                                  ));

#execute dynamic query
prepare stmt from @migrationQuery;
execute stmt;
deallocate prepare stmt;