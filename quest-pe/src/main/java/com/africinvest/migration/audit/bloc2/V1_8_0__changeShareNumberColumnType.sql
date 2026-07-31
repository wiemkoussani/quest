-- Vérifie si la table existe
SET @table_exists = (
    SELECT COUNT(*)
    FROM information_schema.tables 
    WHERE table_schema = DATABASE()
      AND table_name = 'fund_cashflow_AUD'
);

-- Si la table existe
SET @column_exists = (
    SELECT COUNT(*)
    FROM information_schema.columns 
    WHERE table_schema = DATABASE()
      AND table_name = 'fund_cashflow_AUD'
      AND column_name = 'shareNumber'
);

-- Exécute dynamiquement la modification si les deux existent
SET @sql = IF(@table_exists = 1 AND @column_exists = 1,
    'ALTER TABLE fund_cashflow_AUD MODIFY shareNumber VARCHAR(255);',
    'SELECT "No changes needed";'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;