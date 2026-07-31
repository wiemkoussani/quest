delete
from Parameter
where type = "TEMPERATURE";
delete
from OrderedParameter
where type = "TEMPERATURE";

delete
from Parameter
where id in (select id from OrderedParameter)
  and type in (select type from OrderedParameter);


delete
from Parameter
where type = "COMPLETION_INDICATOR"
  AND id in (select id from SynonymParameter);



delete
from Parameter
where type = "ACTION_PLAN_CATEGORY"
  AND id in (select id from ActionPlanCategoryParameter);


delete
from Parameter
where type = "SUPER_INVESTMENT_TYPE"
  AND id in (select id from InvestmentTypeParameter);

delete
from Parameter
where type = "COMMITTEE_DECISION"
  AND id in (select id from CommitteeDecisionParameter);