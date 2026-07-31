package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.Meeting;
import com.africinvest.erp.domain.parameter.MeetingCategory;
import java.util.Date;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

public interface MeetingRepository extends GenericDeleteRepository<Meeting, Long>,
    RevisionRepository<Meeting, Long, Integer> {


  @Query("select meeting from Meeting as meeting where meeting.company = ?1 ORDER BY meeting.meetingDate Desc")
  public List<Meeting> findMeetingsByCompany(Company company);

  @Query("select meeting from Meeting as meeting left join meeting.meetingCategory as category where meeting.company = ?1 and category = ?2 ORDER BY meeting.meetingDate Desc")
  public List<Meeting> findMeetingsByCompanyAndCategory(Company company, MeetingCategory category);


  public void deleteByCompany_Id(Long companyId);

  List<Meeting> findByParticipantsContains(AfricinvestEntitySummary user);

  @Query("select meeting from Meeting as meeting join meeting.participants as part where meeting.meetingDate >= ?2 and meeting.meetingDate <= ?3 and part.id = ?1")
  List<Meeting> findUserMeetingsBetweenDates(Long userId, Date startDate, Date endDate);

  Page<Meeting> findAll(Specification specification, Pageable pageable);

  @Modifying
  @NativeQuery("delete from MEETING_AE_SUMMARY where AE_SUMMARY_ID = ?1")
  void deleteRelatedTo(Long summaryId);
}
