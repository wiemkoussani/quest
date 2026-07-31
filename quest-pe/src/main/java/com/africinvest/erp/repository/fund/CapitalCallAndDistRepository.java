package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.Fund;

import java.util.Date;
import java.util.List;

import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CapitalCallAndDistRepository extends GenericDeleteRepository<CapitalCallAndDist, Long>,
    RevisionRepository<CapitalCallAndDist, Long, Integer>,
    CapitalCallAndDistRepositoryCustom, JpaSpecificationExecutor<CapitalCallAndDist> {

  public List<CapitalCallAndDist> findAll();

  public Page<CapitalCallAndDist> findByFundIdOrderByDateDesc(Long id, Pageable pageable);

  public Long countByFundId(Long id);

  public Page<CapitalCallAndDist> findByOrderByDateDesc(Pageable pageable);

  public List<CapitalCallAndDist> findAllByOrderByDateDesc();

  public List<CapitalCallAndDist> findByInvestorId(Long investorId);

  public List<CapitalCallAndDist> findByFundIdOrderByDateAsc(Long id);

    List<CapitalCallAndDist> findByTypeCashflow_TypeOrderByDateAsc(
            InvestorCashflowTypeEnum type
    );
    List<CapitalCallAndDist> findByFundIdAndTypeCashflow_TypeOrderByDateAsc(
            Long fundId,InvestorCashflowTypeEnum type
    );
    List<CapitalCallAndDist> findByFundIdAndTypeCashflow_TypeAndDateLessThanEqualOrderByDateAsc(
            Long fundId,InvestorCashflowTypeEnum type, Date date
    );
  public void deleteByFund(Fund fund);

}
