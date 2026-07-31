update ComplianceEntityField
set DTYPE="ComplianceEntityField"
where customField_id is null;

update ComplianceEntityField
set DTYPE="ComplianceEntityCustomField"
where customField_id is not null;

