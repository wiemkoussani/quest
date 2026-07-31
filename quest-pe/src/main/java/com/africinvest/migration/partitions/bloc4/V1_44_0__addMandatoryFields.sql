insert into OverviewFields (id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                            relatedFieldSetEnum, labelKey, visibilityKey)
select max(id) + 1,
       'Main Contacts',
       null,
       92,
       1,
       0,
       null,
       null
from OverviewFields;
insert into OverviewFields (id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                            relatedFieldSetEnum, labelKey, visibilityKey)
select max(id) + 1,
       'Legal Form',
       null,
       61,
       1,
       0,
       null,
       null
from OverviewFields;
insert into OverviewFields (id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                            relatedFieldSetEnum, labelKey, visibilityKey)
select max(id) + 1,
       'Single or Multi country investment',
       null,
       94,
       0,
       12,
       null,
       null
from OverviewFields;
insert into OverviewFields (id, label, lastModification, mandatoryFieldsEnum, relatedEntityEnum,
                            relatedFieldSetEnum, labelKey, visibilityKey)
select max(id) + 1,
       'Allocation Criteria',
       null,
       95,
       0,
       12,
       null,
       null
from OverviewFields;
update OverviewFields
set mandatoryFieldsEnum = 96
where label = "Investment Range";


