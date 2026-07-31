insert into KycContact(id, pepDescription, isPep, issuesDescription, haveReputationIssues,
                       fatcaStatusType, fatcaDescription, contact_id)
select id,
       pepDescription,
       isPep,
       issuesDescription,
       haveReputationIssues,
       fatcaStatusType,
       fatcaDescription,
       id
from Contact;
