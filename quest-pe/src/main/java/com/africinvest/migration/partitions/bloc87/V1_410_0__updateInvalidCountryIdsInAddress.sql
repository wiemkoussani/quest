update Address
set country_id = null
where country_id not in (select id
                         from Country);