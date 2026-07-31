package com.africinvest.erp.service.Fund;

import com.africinvest.erp.domain.fund.FundPerformance;
import com.africinvest.erp.dto.fund.ValuationParametersDto;
import com.africinvest.erp.exception.FundNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;

public interface IValuationSimulator {

  public FundPerformance simulateFundPerformanceValuation(Long fundId,
      ValuationParametersDto valParametersDto)
      throws FundNotFoundException, IllegalStatementException;

}
