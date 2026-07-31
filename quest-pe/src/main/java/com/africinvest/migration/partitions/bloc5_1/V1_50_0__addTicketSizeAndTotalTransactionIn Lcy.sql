insert into OverviewFields (id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                            relatedFieldSetEnum, labelKey, visibilityKey)
select max(id) + 1,
       'Fund Investment Size (In LCY)',
       null,
       99,
       0,
       7,
       "EDIT_DEAL_COMPANY_OVERVIEW.FUND_INVESTMENT_SIZE_LCY",
       null
from OverviewFields;
insert into OverviewFields (id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                            relatedFieldSetEnum, labelKey, visibilityKey)
select max(id) + 1,
       'Total Transaction Size (In LCY)',
       null,
       98,
       0,
       7,
       null,
       null
from OverviewFields;


