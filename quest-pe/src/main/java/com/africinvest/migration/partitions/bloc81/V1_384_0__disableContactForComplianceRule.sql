update AfricinvestEntitySummary
set active = 0
where id = -1;

update Contact
set disabled = 1
where id = -1;