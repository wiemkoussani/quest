package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.enumerations.Cashflow.CalculationMethodEnum;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface FundCashflowRepository extends CrudRepository<FundCashflow, Long>,
    FundCashflowRepositoryCustom, RevisionRepository<FundCashflow, Long, Integer>,
    JpaSpecificationExecutor<FundCashflow> {

  public List<FundCashflow> findAll();

  List<FundCashflow> findAllByDealIdIn(List<Long> dealIds);

  public Page<FundCashflow> findByFundIdOrderByDateDesc(Long id, Pageable pageable);

  public Long countByFundId(Long id);

  boolean existsByInstrumentId(Long instrumentId);

  boolean existsByFundId(Long fundId);

  public List<FundCashflow> findByFundIdAndCompanyIdOrderByDateAscIdAsc(Long idFund, Long idCompany);
  public List<FundCashflow> findByInstrumentIdOrderByDateAscIdAsc(Long idInstrument);


  public List<FundCashflow> findByFundIdAndCompanyId(Long idFund, Long idCompany);

  @EntityGraph(attributePaths = {"exitType", "transactionNature", "valuationMethod", "currency", "loanPortion", "cashflowStage", "options"})
  public Set<FundCashflow> findByFundIdAndCompanyIdAndDateLessThanEqual(Long idFund, Long idCompany,
      Date date);

  public Page<FundCashflow> findByOrderByDateDesc(Pageable pageable);

  @Query("select fundCashflow from FundCashflow as fundCashflow inner join fundCashflow.fund as fund inner join fundCashflow.company as company inner join fundCashflow.transactionNature as transactionNature where (transactionNature.type = com.africinvest.erp.enumerations.CashflowTypeEnum.DIVESTMENT OR transactionNature.type = com.africinvest.erp.enumerations.CashflowTypeEnum.VALUATION )and (fund.id=?1) and (company.id=?2) and (fundCashflow.id != ?3) ORDER BY date DESC")
  public List<FundCashflow> findMaxDivestmentCashflowByFundAndCompany(Long fundId, Long companyId,
      Long cashflowId,
      Pageable pageable);

  @Query("select fundCashflow from FundCashflow as fundCashflow inner join fundCashflow.fund as fund inner join fundCashflow.company as company inner join fundCashflow.transactionNature as transactionNature where (transactionNature.type = com.africinvest.erp.enumerations.CashflowTypeEnum.INVESTMENT)and (fund.id=?1) and (company.id=?2) and (fundCashflow.id != ?3) ORDER BY date")
  public List<FundCashflow> findMinInvestmentCashflowByFundAndCompany(Long fundId, Long companyId,
      Long cashflowId,
      Pageable pageable);

  public List<FundCashflow> findByFundIdOrderByDateDesc(Long id);

  @Query("select distinct fundCashflow from FundCashflow as fundCashflow inner join fundCashflow.fund as fund where fund.id in(select distinct fund.id from Fund as fund inner join fund.shareholders as Shareholding where Shareholding.investor.id=?1) And fund.id =?2")
  public List<FundCashflow> findCashflowByInvestor(Long investorId, Long fundId);

  @Query("select distinct fundCashflow from FundCashflow as fundCashflow inner join fundCashflow.fund as fund where fund.id in(select distinct fund.id from Fund as fund inner join fund.shareholders as Shareholding where Shareholding.investor.id=?1) And fund.id =?2")
  public Page<FundCashflow> findCashflowPageByInvestor(Long investorId, Long fundId,
      Pageable pageable);

  public List<FundCashflow> findByFundIdAndCompanyIdAndTransactionNatureTypeAndDate(Long companyId,
      Long fundId, CashflowTypeEnum type, Date date);

  @Query("select distinct fundCashflow from FundCashflow as fundCashflow inner join fundCashflow.fund as fund where fundCashflow.transactionNature.type = com.africinvest.erp.enumerations.CashflowTypeEnum.INVESTMENT and fund.id in(select distinct fund.id from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id=?1)")
  public List<FundCashflow> findInvestmentCashflowByInvestorId(Long investorId);

  @Query("select distinct fundCashflow from FundCashflow as fundCashflow inner join fundCashflow.fund as fund where fundCashflow.transactionNature.type = com.africinvest.erp.enumerations.CashflowTypeEnum.INVESTMENT and fundCashflow.date <= ?2 and fund.id in(select distinct fund.id from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id=?1)")
  public List<FundCashflow> findInvestmentCashflowByInvestorIdAndDateBefore(Long investorId,
      Date cuttOffDate);

  @Query("select distinct fundCashflow from FundCashflow as fundCashflow inner join fundCashflow.fund as fund where fundCashflow.transactionNature.type = com.africinvest.erp.enumerations.CashflowTypeEnum.INVESTMENT and fund.id = ?1")
  public List<FundCashflow> findInvestmentCashflowByFundId(Long fundId);

  @Query("select distinct fundCashflow from FundCashflow as fundCashflow inner join fundCashflow.fund as fund where fundCashflow.transactionNature.type = com.africinvest.erp.enumerations.CashflowTypeEnum.INVESTMENT and fundCashflow.date <= ?2 and fund.id = ?1")
  public List<FundCashflow> findInvestmentCashflowByFundIdAndDateBefore(Long fundId,
      Date cutOffDate);

  @Query("select distinct count(fundCashflow) from FundCashflow as fundCashflow inner join fundCashflow.fund as fund where fund.id in(select distinct fund.id from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id=?1) And fund.id =?2")
  public Long countCashflowsByInvestor(Long investorId, Long fundId);

  @Query("select fundCashflow from FundCashflow as fundCashflow where"
      + "  fundCashflow.fund.id=?1 and fundCashflow.company.id=?2 and fundCashflow.date in "
      + " (select max(fundCashfl.date) from FundCashflow as fundCashfl where fundCashfl.fund.id=?1 and fundCashfl.company.id=?2"
      + " and fundCashfl.transactionNature in "
      + " (select investementCashflowType from InvestementCashflowType as investementCashflowType where"
      + " investementCashflowType.type = com.africinvest.erp.enumerations.CashflowTypeEnum.VALUATION and investementCashflowType.active=true)) or"
      + " (fundCashflow.fund.id=?1 and fundCashflow.company.id=?2 and fundCashflow.transactionNature.id not in "
      + " (select investementCashflowType.id from com.africinvest.erp.domain.parameter.InvestementCashflowType as investementCashflowType where "
      + " investementCashflowType.type = com.africinvest.erp.enumerations.CashflowTypeEnum.VALUATION and investementCashflowType.active=true))")
  public List<FundCashflow> findCashflowByFundIdAndCompanyId(Long fundId, Long companyId);

  @Query("select new map(deal.id as dealId,fc as cashflow)from FundCashflow fc, Deal deal where fc.company.id=deal.company.id AND fc.fund.id=deal.firstInvestment.investmentEntity.id")
  public List<Map<String, Object>> findAllGroupByCompanyIdAndFundId();

  @Query("from FundCashflow as fc where fc.id = :id")
  public FundCashflow findByCashflowId(Long id);

  @Query("select distinct fundCashflow.date from FundCashflow as fundCashflow inner join fundCashflow.transactionNature as transactionNature where transactionNature.type = com.africinvest.erp.enumerations.CashflowTypeEnum.VALUATION ORDER BY fundCashflow.date DESC")
  public List<Date> findValuationDates();

  @Query("select distinct fundCashflow.date from FundCashflow as fundCashflow inner join fundCashflow.transactionNature as transactionNature where transactionNature.type = com.africinvest.erp.enumerations.CashflowTypeEnum.VALUATION and fundCashflow.fund.id=:fundId ORDER BY fundCashflow.date DESC")
  public List<Date> findValuationDatesByFund(Long fundId);

  //public List<FundCashflow> findByFundIdAndCompanyIdOrderByDateAsc(Long idFund, Long idCompany);

  Optional<FundCashflow> findFirstByFundIdAndCompanyIdOrderByDateDesc(Long fundId, Long companyId);

  List<FundCashflow> findAllByLoanId(Long loanId);

  List<FundCashflow> findAllByLoanIn(List<Loan> loans);

  @NativeQuery("SELECT * FROM fund_cashflow fc WHERE fc.deal_id = :dealId ORDER BY DATE(fc.date) DESC, fc.creationDate DESC LIMIT 1")
  Optional<FundCashflow> findFundCashflowByDeal_IdOrderByDateDesc(@Param("dealId") Long dealId);

  @NativeQuery("SELECT * FROM fund_cashflow fc WHERE fc.fund_id = :fundId AND fc.company_id = :companyId" +
      " AND DATE(fc.date) <= DATE(:date) AND fc.id <> :id ORDER BY DATE(fc.date) DESC, fc.creationDate DESC")
  List<FundCashflow> findOtherFundCashflowsBeforeDate(@Param("id") Long id, @Param("fundId") Long fundId,
      @Param("companyId") Long companyId,
      @Param("date") Date date);

  @NativeQuery("SELECT * FROM fund_cashflow fc WHERE fc.fund_id = :fundId AND fc.company_id = :companyId" +
      " AND DATE(fc.date) <= DATE(:date) ORDER BY DATE(fc.date) DESC, fc.creationDate DESC")
  List<FundCashflow> findFundCashflowsBeforeDate(@Param("fundId") Long fundId, @Param("companyId") Long companyId,
      @Param("date") Date date);

  @NativeQuery("SELECT * FROM fund_cashflow fc WHERE fc.fund_id = :fundId AND fc.company_id = :companyId" +
      " ORDER BY DATE(fc.date) ASC, fc.creationDate ASC")
  List<FundCashflow> findAllCompanyFundCashflowsOrderByDateASC(@Param("fundId") Long fundId, @Param("companyId") Long companyId);

  @NativeQuery("SELECT * FROM fund_cashflow fc WHERE fc.fund_id = :fundId AND fc.company_id = :companyId" +
      " AND DATE(fc.date) <= DATE(:date) AND fc.id <> :id ORDER BY DATE(fc.date) ASC, fc.creationDate ASC")
  List<FundCashflow> findAllOtherCompanyFundCashflowsBeforeDateOrderByDateASC(@Param("id") Long id, @Param("fundId") Long fundId,
      @Param("companyId") Long companyId,
      @Param("date") Date date);

  @NativeQuery("SELECT * FROM fund_cashflow fc WHERE fc.fund_id = :fundId AND fc.company_id = :companyId AND fc.instrument_id = :instrumentId" +
          " AND DATE(fc.date) <= DATE(:date) AND fc.id <> :id ORDER BY DATE(fc.date) ASC, fc.creationDate ASC")
  List<FundCashflow> findAllOtherCompanyFundCashflowsByInstrumentBeforeDateOrderByDateASC(@Param("id") Long id, @Param("fundId") Long fundId,
                                                                              @Param("companyId") Long companyId,
                                                                              @Param("date") Date date,
                                                                              @Param("instrumentId") Long instrumentId);

  @NativeQuery("SELECT * FROM fund_cashflow fc WHERE fc.transactionNature_id = :transactionNatureId" +
      " ORDER BY DATE(fc.date) ASC, fc.creationDate ASC")
  List<FundCashflow> findByTransactionNatureOrderByDateASC(@Param("transactionNatureId") Long transactionNatureId);

  @Query(value = "select calculationMethod from FundCashflow fc where fc.fund.id = ?1 and fc.company.id = ?2 and fc.calculationMethod is not null ")
  CalculationMethodEnum findCalculationMethod(Long fundId, Long companyId);

  @Query("select f from FundCashflow f where f.instrument.id= ?1 and f.transactionNature.code = ?2 and f.date <= ?3 order by f.date DESC , f.creationDate DESC ")
  List<FundCashflow> findFundCashflowByInstrumentIdTransactionNatureCodeAndDateLessThanEqualOrderByDateDesc(Long instrumentId,
      String transactionNatureCode, Date date,
      Pageable pageable);
  @Query("select f from FundCashflow f where f.instrument.id= ?1 and f.transactionNature.code = ?2 and f.date <= ?3 order by f.date asc , f.creationDate asc ")
  List<FundCashflow> findFundCashflowByInstrumentIdTransactionNatureCodeAndDateLessThanEqualOrderByDateAsc(Long instrumentId,
                                                                                                            String transactionNatureCode, Date date,
                                                                                                            Pageable pageable);

  @Query("select f from FundCashflow f where f.fund.id= ?1 and f.company.id= ?2 and f.transactionNature.code = ?3 and f.date <= ?4 order by f.date DESC , f.creationDate DESC ")
  List<FundCashflow> findFundCashflowByDealTransactionNatureCodeAndDateLessThanEqualOrderByDateDesc(Long fundId,Long companyId ,String transactionNatureCode, Date date,
                                                                                                            Pageable pageable);
  @Query("select f from FundCashflow f where f.fund.id= ?1 and f.company.id= ?2 and f.transactionNature.code = ?3 and f.date <= ?4 order by f.date asc , f.creationDate asc ")
  List<FundCashflow> findFundCashflowByDealTransactionNatureCodeAndDateLessThanEqualOrderByDateAsc(Long fundId,Long companyId ,String transactionNatureCode, Date date,
                                                                                                    Pageable pageable);
  @NativeQuery(value = "SELECT * FROM fund_cashflow fc " +
            " ORDER BY DATE(fc.date) ASC, fc.creationDate ASC")
  List<FundCashflow> findAllOrderByDateASC();

  List<FundCashflow> findByFundIdAndTransactionNature_TypeAndTransactionNature_SignAndDateLessThanEqualOrderByDateAsc(Long fundId,CashflowTypeEnum type,Long sign,Date date);

  List<FundCashflow> findByFundIdAndCompanyIdAndTransactionNature_TypeAndTransactionNature_SignOrderByDateAsc(Long fundId,Long companyId,CashflowTypeEnum type,Long sign);

  List<FundCashflow> findByTransactionNature_TypeAndTransactionNature_SignOrderByDateAsc(CashflowTypeEnum type,Long sign);

  @Query("""
    select distinct c.name
    from FundCashflow fc
    join fc.instrument i
    join i.currency c
    where fc.deal.id = :dealId
""")
  Set<String> findDistinctCurrenciesByDealId(@Param("dealId") Long dealId);
}
