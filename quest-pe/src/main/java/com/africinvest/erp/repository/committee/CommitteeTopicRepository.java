package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.CommitteeFollowUp;
import com.africinvest.erp.domain.committee.CommitteeTopic;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;


public interface CommitteeTopicRepository extends GenericDeleteRepository<CommitteeTopic, Long> {


    @Query("select  topic.committeeFollowUps from  CommitteeTopic as  topic where topic.deal.id= ?1")
    List<CommitteeFollowUp> findAllCommitteeFollowUpByDealId(Long dealId);

    @Query("select  topic.committeeFollowUps from  CommitteeTopic as  topic where topic.deal.id in  ?1")
    List<CommitteeFollowUp> findAllCommitteeFollowUpByDealIds(List<Long> dealId);

    @Query("select  topic from  CommitteeTopic as  topic where topic.deal.id= ?1")
    List<CommitteeTopic> findAllByDealId(Long dealId);


    @Modifying
    @Query("update CommitteeTopic set relatedTo = null where relatedTo.id =?1")
    void dissociateRelatedToByCompanyId(Long companyId);

    @Modifying
    @Transactional
    @NativeQuery("DELETE FROM committee_topic ct " + "WHERE ct.deal_id IS NOT NULL " + "AND ct.deal_id NOT IN (SELECT id FROM deal)")
    int deleteTopicsWithMissingDeal();

    @Modifying
    @Transactional
    @Query("""
          DELETE FROM CommitteeTopic t
          WHERE t.deal IS NULL
            AND t.id NOT IN (
              SELECT f.committeTopic.id FROM CommitteeFollowUp f
              WHERE f.committeTopic IS NOT NULL
            )
        """)
    void deleteTopicsWithNoDealAndNoFollowUps();


}
