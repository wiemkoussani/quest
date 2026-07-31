

update Company as c
set c.dropboxLink=(select d.dropboxLink from Deal as d where company_id = c.id and dropboxLink is not null LIMIT 1);


update Company as c
set c.financialsCurrency_id=(select d.financialsCurrency_id from Deal as d where company_id = c.id and financialsCurrency_id is not null LIMIT 1);

