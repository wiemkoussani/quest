UPDATE Post
SET visibility = 'PRIVATE'
WHERE visibility IS NULL
   OR visibility = '';
