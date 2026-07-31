package com.africinvest.erp.repository.committee;


import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.committee.PresenceForm;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

public interface PresenceFormRepository extends GenericDeleteRepository<PresenceForm, Long>,
        RevisionRepository<PresenceForm, Long, Integer> {

    @Modifying
    @Query("update PresenceForm p set p.committee=null where p.committee=?1")
    public void deleteCommittee(CommitteeMeeting committee);

    void deleteByCommittee(CommitteeMeeting committee);

    PresenceForm findByNonPermanentMemberAndCommittee(AIUser user, CommitteeMeeting committee);

    void deleteByNonPermanentMemberAndCommittee(AIUser user, CommitteeMeeting committee);
}
