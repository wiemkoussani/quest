package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.ConditionFollowUp;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface ConditionFollowUpRepository extends CrudRepository<ConditionFollowUp, Long>,
        RevisionRepository<ConditionFollowUp, Long, Integer> {

    List<ConditionFollowUp> findByCommitteeFollowUp_Id(Long followUpId);

    @Modifying
    @NativeQuery("delete from cd_follow_up where committeeFollowUp_id in ?1")
    public void deleteConditionFollowUpOwners(List<Long> actionIds);

    public void deleteByCommitteeFollowUp_Id(Long id);

    @Modifying
    @NativeQuery("delete from CONDITION_FOLLOW_UP_AIUSER where AIUSER_ID = ?1")
    void deleteByAiUserId(Long userId);

    @Modifying
    @NativeQuery("""
                delete from CONDITION_FOLLOW_UP_AIUSER
                where CONDITION_FOLLOW_UP_ID in (
                  select id
                  from cd_follow_up
                  where committeeFollowUp_id in ?1
                )
            """)
    void deleteConditionFollowUpAiUsersByCommitteeFollowUpIds(List<Long> followUpIds);
}
