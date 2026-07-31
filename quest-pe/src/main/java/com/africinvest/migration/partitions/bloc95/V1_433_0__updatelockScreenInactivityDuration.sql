UPDATE ai_users
SET lockScreenInactivityDuration = 900
where lockScreenInactivityDuration is NULL;
