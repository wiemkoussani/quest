UPDATE OverviewFieldsStatusConfiguration
SET displayed = true,
    mandatory = false
WHERE associatedField_id IN (SELECT id FROM OverviewFields WHERE label = 'Deal Sources');