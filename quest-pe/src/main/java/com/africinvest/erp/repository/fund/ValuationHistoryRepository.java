package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.ValuationHistory;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ValuationHistoryRepository extends
        GenericDeleteRepository<ValuationHistory, Long>,
    ValuationHistoryRepositoryCustom,
    JpaSpecificationExecutor<ValuationHistory>,
    RevisionRepository<ValuationHistory, Long, Integer> {

  public List<ValuationHistory> findByFundId(Long id);

  public Page<ValuationHistory> findByFundIdOrderByCalculationDate(Long id, Pageable pageable);

  public Page<ValuationHistory> findAll(Specification spec, Pageable pageable);

  public Long countByFundId(Long id);

  @Query("select distinct valuationHistory from ValuationHistory as valuationHistory inner join valuationHistory.fund as fund where fund.id in(select distinct fund.id from Fund as fund inner join fund.fundRaising as fundRaising where fundRaising.investor.id=?1)")
  public Page<ValuationHistory> findValuationByInvestor(Long investorId, Pageable pageable);

  public ValuationHistory findFirstByFund_IdAndCalculationDateBetweenOrderByCalculationDateDesc(
      Long fundId,
      Date startDate, Date endDate);
  public Optional<ValuationHistory> findFirstByFund_IdAndCalculationDateLessThanEqualOrderByCalculationDateDesc(
          Long fundId,
          Date calculation);


  public ValuationHistory findByFund_IdAndCalculationDate(Long fundId, Date calculationDate);

  public void deleteByFund(Fund fund);

  public ValuationHistory findTopByCalculationDateIsLessThanEqualAndFundIdOrderByCalculationDateDesc(
      Date calculationDate, Long fundId);
}
