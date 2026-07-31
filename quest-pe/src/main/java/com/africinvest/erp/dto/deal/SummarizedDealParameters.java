package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SummarizedDealParameters {

  private List<FundNameDto> funds;

  private List<InvestmentTypeDto> investmentTypes;

  private List<ParameterDto> sourceTypes;

  public SummarizedDealParameters() {
    this.funds = new ArrayList<FundNameDto>();
    this.investmentTypes = new ArrayList<InvestmentTypeDto>();
    this.sourceTypes = new ArrayList<ParameterDto>();
  }
}
