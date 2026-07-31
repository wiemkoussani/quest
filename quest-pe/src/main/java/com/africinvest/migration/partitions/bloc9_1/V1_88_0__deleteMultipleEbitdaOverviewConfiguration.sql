delete
from OverviewFieldsStatusConfiguration
where associatedField_id = (select id from OverviewFields where label = "multiple ebitda");
delete
from OverviewFields
where label = "multiple ebitda";

