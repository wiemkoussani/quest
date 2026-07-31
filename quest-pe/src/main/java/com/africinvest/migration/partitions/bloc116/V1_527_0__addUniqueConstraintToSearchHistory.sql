DELETE sh1 FROM search_history sh1
INNER JOIN search_history sh2
ON sh1.deal_id = sh2.deal_id
AND sh1.user_id = sh2.user_id
WHERE sh1.id < sh2.id;

SET @index_exists := (
  SELECT COUNT(1)
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'search_history'
    AND index_name = 'idx_deal_user_unique'
);

SET @sql := IF(
  @index_exists = 0,
  'ALTER TABLE search_history ADD UNIQUE INDEX idx_deal_user_unique (deal_id, user_id)',
  'SELECT 1'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
