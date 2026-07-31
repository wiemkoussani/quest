drop table if exists ChecklistInputKeys;
drop table if exists ChecklistPartialTask_AIUser;
drop table if exists ChecklistPartialTask;
delete FROM ChecklistTask where specificType is null;
