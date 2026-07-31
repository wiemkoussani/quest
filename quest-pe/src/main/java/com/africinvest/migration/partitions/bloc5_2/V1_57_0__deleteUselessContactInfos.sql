delete
from ContactInfo
where id not in (select info_id from Contact_ContactInfo);

