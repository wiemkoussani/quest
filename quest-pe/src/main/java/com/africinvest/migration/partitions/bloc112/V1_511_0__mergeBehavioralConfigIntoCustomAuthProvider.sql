UPDATE password_policy_settings pps
JOIN behavioral_configuration bc ON bc.id = (
    SELECT MAX(id) FROM behavioral_configuration
)
JOIN (
    SELECT MAX(id) as max_id FROM password_policy_settings
) pps_max ON pps.id = pps_max.max_id
SET pps.enableTwoFA = bc.enableTwoFA;