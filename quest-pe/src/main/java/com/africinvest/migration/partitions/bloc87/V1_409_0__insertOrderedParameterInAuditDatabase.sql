INSERT INTO ${auditDatabase}.OrderedParameter_AUD (id, REV, REVTYPE, active, type, value, parameter_rank, sortRank, defaultValue)
select id,
       1,
       0,
       active,
       type,
       value,
       parameter_rank,
       sortRank,
       defaultValue
from OrderedParameter
where id not in (select id from ${auditDatabase}.OrderedParameter_AUD);
