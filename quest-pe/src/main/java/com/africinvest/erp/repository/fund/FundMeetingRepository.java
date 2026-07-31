package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundMeeting;

import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface FundMeetingRepository extends CrudRepository<FundMeeting, Long>,
    RevisionRepository<FundMeeting, Long, Integer> {

  public List<FundMeeting> findAll(Pageable pagble);

  public List<FundMeeting> findAll();

  public Page<FundMeeting> findByFundIdOrderByMeetingDateDesc(Long id, Pageable pageable);

  public void deleteByFund(Fund fund);

  @Modifying
  @NativeQuery("delete from FUND_MEETING_RELATEDTO where MANAGEMENTMEETING_ID = ?1")
  public void deleteRelatedTo(Long contactId);

  List<FundMeeting> findByParticipantsContains(AfricinvestEntitySummary user);

  @Query("select fm.id from FundMeeting fm where fm.fund.id = :fundId")
  List<Long> findIdsByFundId(@Param("fundId") Long fundId);

  @Modifying
  @NativeQuery("""
              delete from FUND_MEETING_RELATEDTO
              where MANAGEMENTMEETING_ID in (:meetingIds)
          """)
  void deleteRelatedToByMeetingIds(@Param("meetingIds") Collection<Long> meetingIds);

  @Modifying
  @Query("delete from FundMeeting fm where fm.fund.id = :fundId")
  void deleteByFundId(@Param("fundId") Long fundId);
}
