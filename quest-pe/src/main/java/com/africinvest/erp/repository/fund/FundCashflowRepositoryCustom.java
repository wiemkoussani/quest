package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.enumerations.CashflowInstrumentEnum;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FundCashflowRepositoryCustom {

  public ResultListWrapper<FundCashflow> findFundCashflowCustom(List<Long> funds,
      List<InvestementCashflowType> transactionNature, List<Long> companies, Date startDate,
      Date endDate,
      boolean lastValuation,

      Pageable pageable, boolean isPageable);

  public ResultListWrapper<FundCashflow> findLastValuationCashflowsByInstrument(List<Long> funds,
      List<Long> companies, Date endDate, CashflowInstrumentEnum cashflowInstrument);

  public Page getRemovedValuationCashflows(int page, int itemPerPage);

  public Page getRemovedNonValuationCashflows(int page, int itemPerPage);


  List<FundCashflow> findValuationPageAtSpecificRevision(Long fundId, Long companyId,
      Integer revisionId,
      int page, int itemPerPage);

  List<FundCashflow> findDealCashflowPageAtSpecificRevision(Long fundId, Long companyId,
      Integer revisionId,
      int page, int itemPerPage);

  List<FundCashflow> findFundCashflowPageAtSpecificRevision(
      Long fundId, Integer revisionId,
      int page, int itemPerPage);

  Long countValuationAtSpecificRevision(Long fundId, Long companyId,
      Integer revisionId);

  Long countDealCashflowAtSpecificRevision(Long fundId, Long companyId,
      Integer revisionId);

  Long countFundCashflowAtSpecificRevision(Long fundId,
      Integer revisionId);

}
