package com.africinvest.erp.repository.crm;

import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Date;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface ActivityRepository
    extends JpaRepository<Activity, Long>,
    ActivityRepositoryCustom,
    JpaSpecificationExecutor<Activity>,
        RevisionRepository<Activity, Long, Integer>,
        GenericDeleteRepository<Activity, Long> {

  @Override
  public Page<Activity> findAll(Pageable pageable);

  public List<Activity> findAll();

  @Query("select activity from Activity as activity inner join activity.relatedTo as fund where fund.id = ?1 and activity.fundRaising = true Order By activity.creationDate Desc ")
  public List<Activity> findActivityRelatedToFund(Long id, Pageable page);

  @Query("select count(activity) from Activity as activity inner join activity.relatedTo as fund where fund.id = ?1 and activity.fundRaising = true")
  public Long countActivityRelatedToFund(Long id);

  @Query("select activity from Activity as activity inner join activity.relatedTo as fund where fund.id = ?1 Order By activity.creationDate Desc ")
  public List<Activity> findAllActivityRelatedToFund(Long id, Pageable page);

  @Query("select count(activity) from Activity as activity inner join activity.relatedTo as fund where fund.id = ?1")
  public Long countAllActivityRelatedToFund(Long id);

  @Query("select activity from Activity as activity inner join activity.relatedTo as investor where investor.id = ?1 and activity.fundRaising = true")
  public List<Activity> findActivityRelatedToInvestor(Long id, Pageable pageable);

  @Query("select count(activity) from Activity as activity inner join activity.relatedTo as investor where investor.id = ?1 and activity.fundRaising = true")
  public Long countActivityRelatedToInvestor(Long id);

  @Query("select distinct activity from Activity as activity inner join activity.relatedTo as company where company.id = ?1")
  public List<Activity> findActivityRelatedToCompany(Long id);

  @Query("select distinct activity from Activity as activity inner join activity.mission as mission where mission.id = ?1")
  public List<Activity> findActivityByMissionId(Long id);

  @Query("select distinct subject from Activity")
  public List<String> findSubject();

  @Query("select distinct notes from Activity")
  public List<String> findNotes();

  // =============================================================================
  @Query("select distinct activity from Activity as activity inner join activity.extParticipants as externalParticipant where externalParticipant.id = ?1 order by activity.creationDate desc NULLS LAST")
  public Page<Activity> getContactActivities(Long contactId, Pageable pageable);

  @Query("select distinct Count(activity) from Activity as activity inner join activity.extParticipants as externalParticipant where externalParticipant.id = ?1")
  public Long ContactActivitiesCount(Long contactId);

  @Query("select distinct count(activity) from Activity as activity inner join activity.relatedTo as investor where investor.id = ?1")
  public Long countInvestorActivities(Long investorId);

  @Modifying
  @NativeQuery("delete from EXTERNAL_PARTICIPANTS where PARTICIPANT_ID = ?1")
  public void deleteExternalParticipant(Long contactId);

  @Modifying
  @NativeQuery("delete from ACTIVITIES_RELATEDTO where AFRICINVESTENTITYSUMMARY_ID = ?1")
  public void deleteRelatedTo(Long contactId);

  void deleteByCompany_Id(Long companyId);

  @Modifying
  @NativeQuery("delete from INTERNAL_PARTICIPANTS where PARTICIPANT_ID = ?1")
  public void deleteInternalParticipant(Long userId);

  @Modifying
  @NativeQuery("update activity set introducer_id = null where introducer_id = ?1")
  public void deleteIntroducer(Long userId);

  public List<Activity> findActivitiesByExtParticipantsAndType(Contact extParticipants,
      Parameter type);


  @Query(value = "select activity from Activity as activity join activity.intParticipants as intPart where activity.introducedDate >= ?2 and activity.introducedDate <= ?3 and intPart = ?1 ")
  List<Activity> findUserActivitiesBetweenDates(AIUser user, Date startDate, Date endDate);


  @Query("select a from Activity a where a.externalEvent.id in ?1")
  List<Activity> findAllByExternalEvent_IdIn(List<Long> externalEventIds);

  @NativeQuery("SELECT a.* FROM activity a " +
      "JOIN activity__documents ad ON a.id = ad.activity_id " +
      "WHERE ad.documents_id = :documentId")
  List<Activity> findActivitiesByDocumentId(@Param("documentId") Long documentId);
}
