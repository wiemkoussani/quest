SET @columnExists = 0;
#get current database
SET @dbname = DATABASE();

#check if parent_field_id exists or not!
SELECT count(*)
into @columnExists
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_NAME = 'custom_field'
  AND COLUMN_NAME = 'parent_field_id'
  and TABLE_SCHEMA = @dbname;

#if yes then, migrate data
SET @migrationQuery = (SELECT IF(
                                          (@columnExists) > 0,
                                          CONCAT(
                                                  "INSERT INTO custom_field_subfield (parent_field_id, subfield_id) ",
                                                  "SELECT parent_field_id, id ",
                                                  "FROM custom_field ",
                                                  "WHERE parent_field_id IS NOT NULL; "),
                                          "SELECT 1"
                                  ));

#execute dynamic query
prepare stmt from @migrationQuery;
execute stmt;
deallocate prepare stmt;