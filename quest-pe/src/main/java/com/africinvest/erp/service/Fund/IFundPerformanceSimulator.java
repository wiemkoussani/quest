package com.africinvest.erp.service.Fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundPerformance;
import com.africinvest.erp.domain.fund.FundPerformanceUsefulCollectionsWrapper;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.FundGridDto;
import com.africinvest.erp.dto.fund.ValuationFilterDto;
import com.africinvest.erp.dto.fund.ValuationHistoryDto;
import com.africinvest.erp.dto.fund.ValuationParametersDto;
import com.africinvest.erp.exception.FundNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.PageRequest;

public interface IFundPerformanceSimulator {

  public void simulateFundPerformanceGrid(
      Date calculationDate,
      FundPerformanceUsefulCollectionsWrapper fundPerformanceUsefulCollectionsWrapper,
      Vector<FundGridDto> fundDtoList,
      Long fundId,
      int fundIndex,
      PartialCashflow investorCashflow
  )
      throws IllegalStatementException;

  public FundGridDto simulateFundPerformanceGrid(
      Date calculationDate,
      FundPerformanceUsefulCollectionsWrapper fundPerformanceUsefulCollectionsWrapper,
      Vector<FundGridDto> fundDtoList,
      Fund fund,
      int fundIndex,
      List<Deal> deals) throws IllegalStatementException;

  public ValuationHistoryDto saveValuationHistory(Long fundId, ValuationParametersDto param,
      FundPerformance performance, Long valuationId) throws FundNotFoundException;

  public ResultListWrapper<ValuationHistoryDto> getValuationHistoryByFundId(Long fundId,
      int pageNumber,
      int itemPerPage, Integer revisionId);

  public ResultListWrapper<ValuationHistoryDto> getAllValuationHistoryByFundId(Long fundId, Integer revisionId);

  ResultListWrapper<ValuationHistoryDto> getValuationHistory(
      PageRequest pageRequest, SpecificationConfig specificationConfig, ValuationFilterDto filter);

  List<ValuationHistoryDto> getValuationHistoryForModel(@NotNull Long fundId);

  public ResultListWrapper<ValuationHistoryDto> getValuationHistoryByInvestor(int pageNumber,
                                                                              int itemPerPage);

  public List<Date> getAllValuationHistoryDate();

  public List<Date> getValuationHistoryDate(Long fundId);

  public Date getLastValuationHistoryDate();

  public ValuationHistoryDto getValuationHistoryRevisionById(Long entityId, Integer revisionNumber);
}
