delete
FROM ComplianceEntityField
where DTYPE = 'ComplianceEntityCustomField'
  and customField_id is not null
  and customField_id not in (select id from custom_field);