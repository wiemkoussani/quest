package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.CommitteeFollowUp;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import java.util.Collection;
import java.util.List;
import java.util.Collection;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;


public interface CommitteeFollowUpRepository extends GenericDeleteRepository<CommitteeFollowUp, Long>,
    JpaSpecificationExecutor<CommitteeFollowUp>,
    RevisionRepository<CommitteeFollowUp, Long, Integer> {

  List<CommitteeFollowUp> findByCommitteTopic_IdAndCommittee_Id(Long topicId, Long committeeId);


  @Modifying
  @NativeQuery("delete from committee_follow_up__attachement where committee_follow_up_id=?1")
  public void deleteFollowUpDocument(Long followUpId);


  @Modifying
  @Transactional
  @Query("""
        DELETE FROM CommitteeFollowUp f
        WHERE f.committeTopic.id IN (
          SELECT t.id FROM CommitteeTopic t WHERE t.deal IS NULL
        )
      """)
  void deleteFollowUpsWithTopicHavingNoDeal();

  @Modifying
  @NativeQuery("""
          delete from cd_follow_up
          where committeeFollowUp_id in (:followUpIds)
      """)
  void deleteCdFollowUpByCommitteeFollowUpIds(@Param("followUpIds") Collection<Long> followUpIds);

  @Modifying
  @NativeQuery("""
          delete from CONDITION_FOLLOW_UP_AIUSER
          where CONDITION_FOLLOW_UP_ID in (
              select id
              from cd_follow_up
              where committeeFollowUp_id in (:followUpIds)
          )
      """)
  void deleteConditionFollowUpUsersByCommitteeFollowUpIds(@Param("followUpIds") Collection<Long> followUpIds);
}
