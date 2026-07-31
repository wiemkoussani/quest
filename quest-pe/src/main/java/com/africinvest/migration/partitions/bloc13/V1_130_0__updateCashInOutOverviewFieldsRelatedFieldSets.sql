UPDATE OverviewFields
SET relatedFieldSetEnum = 17
WHERE label = 'Cash In (in FCY)'
   OR label = 'Cash Out (in FCY)'
   OR label = 'Anticipated ownership(%)';