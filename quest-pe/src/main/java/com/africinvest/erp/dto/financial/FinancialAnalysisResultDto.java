package com.africinvest.erp.dto.financial;

import com.africinvest.erp.dto.company.CompanyNameDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialAnalysisResultDto {

  private List<FinancialBankingDto> banking;

  private CompanyNameDto company;

  private List<FinancialClassicDto> classic;

  private List<FinancialInsuranceDto> insurance;

  public FinancialAnalysisResultDto() {
    this.banking = new ArrayList<FinancialBankingDto>();
    this.classic = new ArrayList<FinancialClassicDto>();
    this.insurance = new ArrayList<FinancialInsuranceDto>();
  }
}
