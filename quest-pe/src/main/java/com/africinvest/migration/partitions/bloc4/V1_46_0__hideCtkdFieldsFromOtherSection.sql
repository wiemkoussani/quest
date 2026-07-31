update OverviewFields
set visibilityKey='dealCompanyDashboard.ctkdFields'
where relatedFieldSetEnum = 13
  and visibilityKey is null;

update OverviewFields
set labelKey='EDIT_DEAL_COMPANY_OVERVIEW.OPERATION_TYPE'
where label = "Operation Type";
update OverviewFields
set mandatoryFieldsEnum =51
where label = "Operation Type";
update OverviewFields
set relatedFieldSetEnum=12
where label = "Operation Type";
