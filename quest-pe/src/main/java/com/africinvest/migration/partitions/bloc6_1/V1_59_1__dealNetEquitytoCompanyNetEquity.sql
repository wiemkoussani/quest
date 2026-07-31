

update Company as c
set c.netEquity=(select d.netEquity from Deal as d where company_id = c.id and  d.netEquity is not null LIMIT 1);

