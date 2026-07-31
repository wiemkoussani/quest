update Company as c
set c.revenue=(select d.revenue from Deal as d where company_id = c.id and revenue is not null LIMIT 1);


update Company as c
set c.salaries=(select d.salaries from Deal as d where company_id = c.id and salaries is not null LIMIT 1);

