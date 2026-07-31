UPDATE Contact
SET category = 'OTHER'
WHERE category IS NULL;
UPDATE AfricinvestEntitySummary
SET category = 'OTHER'
WHERE type = 'CONTACT'
  AND category IS NULL;