update Company
set netEquity=null
where netEquity = 0;
update Company
set netIncome=null
where netIncome = 0;
update Company
set netDebt=null
where netDebt = 0;
update Company
set turnover=null
where turnover = 0;
update Company
set totalAssets=null
where totalAssets = 0;
update Company
set ebitda=null
where ebitda = 0;
update Company
set numberOfEmployees=null
where numberOfEmployees = 0;
update Deal
set salaries=null
where salaries = 0;

