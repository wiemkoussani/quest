update Address a
set investor_id=(select investor.id from Investor investor where a.id = investor.fullAddress_id);