package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.DelegationDto;
import com.africinvest.erp.dto.parameter.OtherGovernorateDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
public class ProjectDto {
  private Long id;
  private String declarationDepositCertificateNumber;
  private ParameterDto sector;
  private ParameterDto activity;
  private ParameterDto natureOfInvestment;
  private OtherGovernorateDto governorate;
  private DelegationDto delegation;
  private Double approvedInvestmentCost;
  private Double occupationsNumber;
  private Double grantAmount;
  private Date activityStartDate;
  private Double investmentProcessProgressPercentage;
  private Double investmentProcessProgressPercentageCalculated;
  private GrantCompanyDto company;
  private PromoterDto promoter;
  private FinancialPlanDto financialPlan;
  private InvestmentPlanDto investmentPlan;
}
