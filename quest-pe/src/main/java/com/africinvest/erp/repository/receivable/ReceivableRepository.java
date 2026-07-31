package com.africinvest.erp.repository.receivable;

import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.company.AlertCalendarEventDto;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ReceivableRepository
    extends CrudRepository<Receivable, Long>, ReceivableRepositoryCustom,
    JpaSpecificationExecutor<Receivable>, RevisionRepository<Receivable, Long, Integer> {

  public Page<Receivable> findAll(Pageable pageable);

  @Query("select count(receivable) from Receivable as receivable")
  public Long countReceivables();

  @Query("select count(receivable) from Receivable as receivable where receivable.invoiceDate <= ?1")
  public Long countPreviousReceivables(Date date);

  @Query("select count(receivable) from Receivable as receivable where receivable.invoiceDate>=?1")
  public Long countUpcomingReceivables(Date date);

  @Query("select receivable from Receivable as receivable where receivable.invoiceDate <= ?1 ORDER BY receivable.invoiceDate DESC")
  public List<Receivable> findPreviousReceivables(Date date, Pageable pageable);

  @Query("select receivable from Receivable as receivable where receivable.invoiceDate>=?1 ORDER BY receivable.invoiceDate ASC")
  public List<Receivable> findUpComingReceivables(Date date, Pageable pageable);

  public Page<Receivable> findByCompanyId(Long id, Pageable pageable);

  public List<Receivable> findByFundIdAndCompanyId(Long fundId, Long companyId);

  @Query("select receivable from Receivable as receivable where receivable.invoiceDate <= ?1 and receivable.company.id=?2")
  public List<Receivable> findPreviousReceivablesByCompany(Date date, Pageable pageable,
      Long companyId);

  @Query("select receivable from Receivable as receivable where receivable.invoiceDate>=?1 and receivable.company.id=?2")
  public List<Receivable> findUpComingReceivablesByCompany(Date date, Pageable pageable,
      Long companyId);

  public List<Receivable> findByPaidTrue(Pageable pageable);

  public List<Receivable> findByPaidFalse(Pageable pageable);

  public List<Receivable> findByPaidFalseAndCompanyId(Long id, Pageable pageable);

  public List<Receivable> findByPaidTrueAndCompanyId(Long id, Pageable pageable);

  public Long countByPaidTrueAndCompanyId(Long id);

  public Long countByPaidFalseAndCompanyId(Long id);

  public Long countByPaidTrue();

  public Long countByPaidFalse();

  public Long countByCompanyId(Long id);

  @Query("select count(receivable) from Receivable as receivable where receivable.invoiceDate <= ?1 and receivable.company.id=?2")
  public Long countPreviousReceivablesByCompany(Date date, Long companyId);

  @Query("select count(receivable) from Receivable as receivable where receivable.invoiceDate>=?1 and receivable.company.id=?2")
  public Long countUpcomingReceivablesByCompany(Date date, Long companyId);

  @Query("select distinct receivable from Receivable as receivable where receivable.invoiceDate >= ?1 and receivable.invoiceDate <= ?2")
  public List<Receivable> findBetweenDates(Date startDate, Date endDate);

  @Modifying
  @Query("update Receivable r set r.cashflow = null where r.cashflow.id = ?1")
  void updateReceivableWithDeletedCashflow(Long id);

  @Query("select new com.africinvest.erp.dto.company.AlertCalendarEventDto(receivable.calendarEventUID,receivable.calendarEventSequence) from Receivable  as receivable where receivable.id = ?1")
  AlertCalendarEventDto findCalendarUidAndSequenceById(Long receivableId);

  @Query(
      "select distinct receivable from Receivable as receivable where receivable.paymentDate >= ?2 and receivable.paymentDate <= ?3 and "
          +
          " exists (select deal.id from Deal as deal inner join deal.company as company left join deal.dynamicDealTeam.teamMembers as teamMemberInstance where "
          +
          "(deal.investmentTypeParameter.investmentType != com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV) and deal.firstInvestment.investmentEntity.id = receivable.fund.id "
          +
          "and company.id = receivable.company.id and teamMemberInstance.concreteUser = ?1)")
  List<Receivable> findUserReceivableBetweenDates(AIUser user, Date startDate, Date endDate);

  @Query("update Receivable set company = null ,fund = null where id = ?1")
  @Modifying
  void dissociateCompanyAndFundByReceivableId(Long id);

  @Query(value = "select receivable from Receivable as receivable where receivable.id =?1")
  Receivable findReceivableById(Long id);

  @EntityGraph(value = "Receivable.detail", type = EntityGraph.EntityGraphType.LOAD)
  Page<Receivable> findAll(Specification<Receivable> spec, Pageable pageable);

  @EntityGraph(value = "Receivable.detail", type = EntityGraph.EntityGraphType.LOAD)
  List<Receivable> findAll(Specification<Receivable> spec);

  @Query("select r from Receivable  as r where r.capitalCallAndDist.id =?1")
  Receivable findByCapital_Id(Long capitalId);

  List<Receivable> findAll();

  @Query("select r from Receivable r where r.deal.id = ?1 and r.fund.id = ?2")
  List<Receivable> findByDealIdAndFundId(Long dealId, Long FundId);


}
