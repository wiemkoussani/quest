update TaskFormDealFields
set firstInvestment_id = null
where firstInvestment_id not in (select id from InvestmentEntity);
update TaskFormDealFields
set secondInvestment_id = null
where secondInvestment_id not in (select id from InvestmentEntity);
update TaskFormDealFields
set sourceName_id = null
where TaskFormDealFields.sourceName_id not in (select id from AfricinvestEntity);
update TaskFormDealFields
set company_id = null
where company_id not in (select id from AfricinvestEntity);
update TaskFormDealFields
set dealOwner_id = null
where dealOwner_id not in (select id from ai_users);
