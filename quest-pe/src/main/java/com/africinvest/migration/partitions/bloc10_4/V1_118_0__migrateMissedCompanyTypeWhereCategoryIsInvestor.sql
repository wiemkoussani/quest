update Company
 inner join Investor on Company.id=Investor.company_id
    set Company.type_id=Investor.investorCategory_id
where Company.type_id is null;