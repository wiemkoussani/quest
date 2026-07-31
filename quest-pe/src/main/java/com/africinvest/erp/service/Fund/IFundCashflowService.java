package com.africinvest.erp.service.Fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.CashflowFieldSingularValue;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.dto.cashflow.CashflowsSubFundsAndScopes;
import com.africinvest.erp.dto.cashflow.FundCashflowModelDTO;
import com.africinvest.erp.dto.cashflow.PositionCalculationFilterDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;
import com.africinvest.erp.dto.fund.*;
import com.africinvest.erp.dto.position.PositionDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.enumerations.Cashflow.CalculationMethodEnum;
import com.africinvest.erp.enumerations.CashflowSelectionCriteria;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import com.africinvest.erp.exception.CompanyCurrencyNotFoundException;
import com.africinvest.erp.exception.FundCurrencyNotFoundException;
import com.africinvest.erp.exception.ReceivableRelatedCashflowException;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import jakarta.transaction.Transactional;

public interface IFundCashflowService {

  public FundCashflowParametersDto getFundCashflowParameters(String type);

  public FundCashflowDto saveFundCashflow(FundCashflowDto fund);

  BigDecimal getInvestmentRateParam();

  public FundCashflowDto getFundCashflowById(Long fundId);

  public ResultListWrapper<FundCashflowGridDto> getFundCashflowPage(int pageNumber,
      int itemPerPage);

  public ResultListWrapper<FundCashflowGridDto> getFundCashflowByFundId(Long id, int pageNumber,
      int itemPerPage);

  Map<String, Boolean> fundAndShareholderInvestorValidation(Long fundId, Long fundShareholderInvestorId,
      boolean isReceivableCheckCombination);

    @org.springframework.transaction.annotation.Transactional
    boolean existsCashflowByInstrumentId(Long instrumentId);

    @org.springframework.transaction.annotation.Transactional
    boolean existsCashflowByFundId(Long fundId);

    public Map<String, Boolean> fundAndCompanyValidation(Long fundId, Long companyId);

  public ResultListWrapper<FundCashflowGridDto> getFilteredFundCashflow(
      FundCashflowFilterDto filter, int pageNumber,
      int itemsPerPage);

  public void deleteFundCashflow(Long id) throws ReceivableRelatedCashflowException;

  public ResultListWrapper<FundCashflowGridDto> getAllPortalCashflowByInvestor(Long fundId);

  public ResultListWrapper<FundCashflowGridDto> getCashflowsByInvestor(Long fundId, int pageNumber,
      int itemPerPage);

  public ResultListWrapper<FundCashflowDto> getCashflowswithlastValuation(Long fundId,
      Long companyId);

  ResultListWrapper<FundCashflowLiteDto> getCashflowPage(FundCashflowFilterDto filter,
      int page, int itemPerPage,
      SpecificationConfig specificationConfig, Integer revisionId);

  public Map<String, List<FieldConfigurationShortcutDto>> getCashflowFields();

  public FundCashflowDto getFundCashflowReviewById(Long entityId, Integer revisionNumber);

  List<FundCashflow> findAllByLoanId(Long loanId);

  @Transactional
  List<ReportingDistributionDto> getAllCountryPercentageByFund(Long fundId);

  Double convertAmountFromSourceCYToTargetCY(Double amount, Long instrumentID, Long entityID, String entityType)
      throws CompanyCurrencyNotFoundException, FundCurrencyNotFoundException;

  @Transactional
  List<FundCashflowGridDto> getDealInvestementsAndCashflows(Long fundId, Long companyId);

  CalculationMethodEnum getCalculationMethod(Long fundId, Long companyId);

  List<CashflowFieldSingularValue> getCashflowAutoDerivedValue(Long instrumentId, String code, Date date, String sourceFieldKey,
                                                               Long fundId, Long companyId, boolean derivedValueFromTheSameInstrument,
                                                               CashflowSelectionCriteria cashflowSelectionCriteria);

    List<FundCashflow> filterCashflow(Long dealId,Date date,List<Long> instrumentIds, List<InstrumentTypeEnum> instrumentTypes);

    PositionDto recalculatePositionBasedOnCashflowFilter(PositionCalculationFilterDto positionCalculationFilterDto);

  /**
   * Retrieves all fund cashflows for the given fund and company,
   * maps them to {@link FundCashflowModelDTO}, and includes only dynamic (non-static) cashflow fields.
   *
   * @param fundId    the ID of the fund
   * @param companyId the ID of the company
   * @return a list of {@link FundCashflowModelDTO} representing fund cashflows with only dynamic fields and the remaining static fields
   */
  @Transactional
  List<FundCashflowModelDTO> getFundCashflowsWithFinalFields(Long fundId, Long companyId);

  CashflowsSubFundsAndScopes getInvestmentCashflowsSubFundsAndScopesByDeal(Long fundId, Long companyId);

  List<FundCashflowLiteDto> getFundCashflowListByDeal(Long fundId, Long companyId);

  List<FundCashflowLiteDto> getFundCashflowListByInstrument(Long instrumentId);
}
