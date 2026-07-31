update Company as c
set c.financialsCurrency_id=c.currency_id
where c.financialsCurrency_id is null
  and c.currency_id is not null;
