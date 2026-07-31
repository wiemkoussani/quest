package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.ActionFollowUp;
import com.africinvest.erp.domain.userManagement.AIUser;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface ActionFollowUpRepository extends CrudRepository<ActionFollowUp, Long>,
        RevisionRepository<ActionFollowUp, Long, Integer> {

    public void deleteByCommitteeFollowUp_Id(Long id);

    @Modifying
    @NativeQuery("delete from ACTION_FOLLOW_UP_AIUSER where ACTION_FOLLOW_UP_ID in ?1")
    public void deleteActionFollowUpOwners(List<Long> actionIds);

    @Modifying
    @NativeQuery("DELETE FROM ACTION_FOLLOW_UP_AIUSER WHERE AIUSER_ID = ?1")
    void deleteByUserId(Long userId);

    List<ActionFollowUp> findByOwnersContains(AIUser user);

    List<ActionFollowUp> findByCommitteeFollowUp_Id(Long followUpId);
}
