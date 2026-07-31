package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.company.AlertCalendarEventDto;
import java.util.Date;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface AlertRepository
        extends GenericDeleteRepository<Alert, Long>, AlertRepositoryCustom, JpaSpecificationExecutor<Alert>,
    RevisionRepository<Alert, Long, Integer> {

  public List<Alert> findAll();

  @Query("select distinct alert FROM Alert alert JOIN alert.relatedTo r WHERE r = :investor")
  List<Alert> findByRelatedTo(Investor investor);

  @Query("select alert from Alert as alert order by alert.startDate desc")
  public Page<Alert> findAlerts(Pageable pageable);

  @Query("select alert from Alert as alert where alert.startDate <= ?1 order by alert.startDate desc")
  public List<Alert> findPreviousAlerts(Date date, Pageable pageable);

  @Query("select alert from Alert as alert where alert.startDate >=?1 order by alert.startDate asc")
  public List<Alert> findUpComingAlerts(Date date, Pageable pageable);

  @Query("select count(alert) from Alert as alert")
  public Long countAlerts();

  @Query("select count(alert) from Alert as alert where alert.startDate <= ?1")
  public Long countPreviousAlerts(Date date);

  @Query("select count(alert) from Alert as alert where alert.startDate >=?1")
  public Long countUpcomingAlerts(Date date);

  public Page<Alert> findByCompanyId(Long id, Pageable pageable);

  @Query("select alert from Alert as alert where alert.startDate <= ?1 and alert.company.id=?2")
  public List<Alert> findPreviousAlertsByCompany(Date date, Pageable pageable, Long companyId);

  @Query("select alert from Alert as alert where alert.startDate >=?1 and alert.company.id=?2")
  public List<Alert> findUpComingAlertsByCompany(Date date, Pageable pageable, Long companyId);

  public Long countByCompanyId(Long id);

  @Query("select count(alert) from Alert as alert where alert.startDate <= ?1 and alert.company.id=?2")
  public Long countPreviousAlertsByCompany(Date date, Long companyId);

  @Query("select count(alert) from Alert as alert where alert.startDate >=?1 and alert.company.id=?2")
  public Long countUpcomingAlertsByCompany(Date date, Long companyId);

  @Query("select distinct alert from Alert as alert where (alert.startDate >= ?1 and alert.startDate <= ?2) or (alert.endDate >= ?1 and alert.endDate <= ?2)")
  public List<Alert> findBetweenDates(Date startDate, Date endDate);

  public void deleteByFund(Fund fund);

  public void deleteByCompany_Id(Long companyId);

  @Query("select new com.africinvest.erp.dto.company.AlertCalendarEventDto(alert.calendarEventUID,alert.calendarEventSequence) from Alert  as alert where alert.id = ?1")
  AlertCalendarEventDto findCalendarUidAndSequenceById(Long alertId);

  @Query("update Alert set company = null ,fund = null where id = ?1")
  @Modifying
  void dissociateCompanyAndFundByAlertId(Long id);

  @Query(
      "select distinct alert from Alert as alert where ((alert.startDate >= ?2 and alert.startDate <= ?3) or (alert.endDate >= ?2 and alert.endDate <= ?3)) and "
          +
          " exists (select deal.id from Deal as deal inner join deal.company as company left join deal.dynamicDealTeam.teamMembers as teamMemberInstance where "
          +
          "(deal.investmentTypeParameter.investmentType != com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) and deal.firstInvestment.investmentEntity.id = alert.fund.id "
          +
          "and company.id = alert.company.id and teamMemberInstance.concreteUser = ?1)")
  public List<Alert> findUserAlertBetweenDates(AIUser user, Date startDate, Date endDate);

  @Query(value = "select alert from Alert as alert where alert.id = ?1")
  Alert findAlertById(Long id);

  @Query("select distinct alert FROM Alert alert JOIN alert.relatedTo r WHERE ((alert.startDate >= :startDate AND alert.startDate <= :endDate) OR (alert.endDate >= :startDate AND alert.endDate <= :endDate)) AND r IN :relatedToList")
  List<Alert> findAlertsByRelatedToAndBetweenDates(Date startDate, Date endDate, List<AfricinvestEntity> relatedToList);
}