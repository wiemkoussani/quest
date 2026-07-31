update ActionFollowUp
set committeeFollowUp_id=null
where committeeFollowUp_id not in (select id from CommitteeFollowUp);

update ActionFollowUp
set committeeTopic_id=null
where committeeTopic_id not in (select id from CommitteeTopic);