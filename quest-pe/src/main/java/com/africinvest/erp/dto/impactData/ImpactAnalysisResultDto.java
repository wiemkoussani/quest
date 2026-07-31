package com.africinvest.erp.dto.impactData;

import com.africinvest.erp.dto.company.CompanyNameDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ImpactAnalysisResultDto {

  private List<ImpactBankingDto> banking;

  private CompanyNameDto company;

  private List<ImpactClassicDto> classic;

  private List<ImpactInsuranceDto> insurance;

  public ImpactAnalysisResultDto() {
    this.banking = new ArrayList<ImpactBankingDto>();
    this.classic = new ArrayList<ImpactClassicDto>();
    this.insurance = new ArrayList<ImpactInsuranceDto>();
  }
}
