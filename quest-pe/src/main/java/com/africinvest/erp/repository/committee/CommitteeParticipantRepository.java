package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.committee.CommitteeParticipant;
import com.africinvest.erp.domain.userManagement.AIUser;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface CommitteeParticipantRepository extends CrudRepository<CommitteeParticipant, Long>,
        RevisionRepository<CommitteeParticipant, Long, Integer> {

    public void deleteByUser_IdAndAndCommittee(Long userId, CommitteeMeeting committeeMeeting);

    public void deleteCommitteeParticipantByCommittee(CommitteeMeeting committee);

    public CommitteeParticipant findByUser_IdAndCommittee(Long userId,
                                                          CommitteeMeeting committeeMeeting);

    @Transactional
    @Modifying
    @Query("DELETE FROM CommitteeParticipant cp WHERE cp.user = :user")
    void deleteByUser(@Param("user") AIUser user);
}
