delete
from Address
where contact_id not in (select id
                         from Contact);
delete
from Address
where address is null
  and city is null
  and zipCode is null
  and state is null
  and type_id is null
  and country_id is null
  and id not in (select fullAddress_id
                 from Investor
                 where fullAddress_id is not null
                 union
                 select fullAddress_id
                 from Company
                 where fullAddress_id is not null);

