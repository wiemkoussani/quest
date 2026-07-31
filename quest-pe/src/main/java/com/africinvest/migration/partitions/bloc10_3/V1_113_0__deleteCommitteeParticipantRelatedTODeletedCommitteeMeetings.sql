delete
from CommitteeParticipant
where committee_id not in (select id from CommitteeMeeting);
