package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

import java.util.Date;
import java.util.List;

public interface CommitteeMeetingRepository
        extends GenericDeleteRepository<CommitteeMeeting, Long>, CommitteeMeetingRepositoryCustom,
        JpaSpecificationExecutor<CommitteeMeeting>,
        RevisionRepository<CommitteeMeeting, Long, Integer> {

    public Page<CommitteeMeeting> findAllByOrderByDateDesc(Pageable pageable);

    public Page<CommitteeMeeting> findAllByCompanyId(Long companyId, Pageable pageable);

    List<CommitteeMeeting> findAllByDealId(Long dealId);

    List<CommitteeMeeting> findAllByDealIdIn(List<Long> dealIds);

    CommitteeMeeting findByDealAndCommitteeMemberType_ValueAndDate(Deal deal, String value, Date date);


    @Query("SELECT committeeMeeting FROM CommitteeMeeting as committeeMeeting where committeeMeeting.fund.id = ?1 ")
    List<CommitteeMeeting> findAllByFundId(Long fundId);

    public Page<CommitteeMeeting> findByCommitteeMemberType_IdOrderByDate(Long typeId,
                                                                          Pageable pageable);

    public Long countByCommitteeMemberType_Id(Long id);

    //public Long countByTopicsIn(List<CommitteeTopic> topics);

    @Modifying
    @NativeQuery("delete from COMMITTEE_TOPICS where TOPIC_ID = ?1 and COMMITTEE_ID = ?2")
    public void deleteCommitteeTopicRelation(Long topicId, Long committeeId);

    public Page<CommitteeMeeting> findAll(Specification spec, Pageable pageable);

    @Modifying
    @NativeQuery("UPDATE committee_meeting cm SET cm.deal_id = null")
    void resetRelatedDeals();

    @Query("""
                SELECT DISTINCT cm
                FROM CommitteeMeeting cm
                JOIN cm.documents d
                WHERE d.id = :documentId
            """)
    List<CommitteeMeeting> findCommitteeMeetingByDocumentId(Long documentId);

    @Query("""
                SELECT DISTINCT cm
                FROM CommitteeMeeting cm
                JOIN cm.followUps fu
                JOIN fu.attachement d
                WHERE d.id = :documentId
            """)
    List<CommitteeMeeting> findByFollowUpDocumentId(Long documentId);

    @Query("select c from CommitteeMeeting c")
    List<CommitteeMeeting> findAll();

}
