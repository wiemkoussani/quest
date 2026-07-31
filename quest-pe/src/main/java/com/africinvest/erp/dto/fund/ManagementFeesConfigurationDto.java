package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.investor.InvestorNameDto;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ManagementFeesConfigurationDto {

  private Long id;

  private Integer year;

  private Double subjectToManagementFees;

  private Double costOfInvestment;

  private Double annualFees;

  private Date beginOfInvestmentDate;

  private Date endOfInvestmentDate;

  private Date beginOfDivestmentDate;

  private Date endOfDivestmentDate;

  private List<InvestorNameDto> includedInvestors;

  private List<InvestorNameDto> excludedInvestors;

  public ManagementFeesConfigurationDto() {

  }
}
