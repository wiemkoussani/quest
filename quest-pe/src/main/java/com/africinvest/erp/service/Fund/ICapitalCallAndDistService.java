package com.africinvest.erp.service.Fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Forex;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.CapitalCallAndDistDto;
import com.africinvest.erp.dto.fund.CapitalCallAndDistFilter;
import com.africinvest.erp.dto.fund.CapitalCallAndDistParametersDto;
import org.springframework.data.domain.PageRequest;

public interface ICapitalCallAndDistService {

  public CapitalCallAndDistParametersDto getCapitalCallAndDistParameters();

  public CapitalCallAndDistDto saveCapitalCallAndDist(CapitalCallAndDistDto fund);

  void recalculateFundConstitutionDate(Fund fund);

  public CapitalCallAndDistDto getCapitalCallAndDistById(Long fundId);

  public ResultListWrapper<CapitalCallAndDistDto> getCapitalCallAndDistPage(int pageNumber);


  public void deleteCapitalCallAndDist(Long id);

  public ResultListWrapper<CapitalCallAndDistDto> getFiltredCapitalCallAndDist(
      CapitalCallAndDistFilter capitalCallAndDistFilter, int pageNumber, int itemsPerPage);

  ResultListWrapper<CapitalCallAndDistDto> getCapitalCallPage(CapitalCallAndDistFilter filter,
      PageRequest page,
      SpecificationConfig specificationConfig, Integer revisionId);


  public CapitalCallAndDistDto getCapitalCallAndDistRevisionById(Long entityId,
      Integer revisionNumber);

  CapitalCallAndDistDto convertFundCcyAmountToAmount(CapitalCallAndDistDto callAndDistDto);

  CapitalCallAndDistDto convertAmountToFundCcyAmount(CapitalCallAndDistDto callAndDistDto);

  Fund getFundShareholdingFund(Long fundId);

  double determineConversionRate(Forex closestForex, Currency fundCurrency, Currency loanCurrency, boolean toFccy);

  double convertPortionValues(double commitment, double conversionRate);
}
