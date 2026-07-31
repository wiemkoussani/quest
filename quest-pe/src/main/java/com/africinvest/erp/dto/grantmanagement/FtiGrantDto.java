package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class FtiGrantDto {
  protected Long id;
  private String benefitGrantDecisionNumber;
  private InvestmentPlanDto investmentPlan;
  private FinancialPlanDto financialPlan;
  private PromoterDto promoter;
  private ProjectDto project;
  private Double amount;
  private GrantTypeEnum benefitName;
  private GrantStatusEnum status;
  private Boolean hasInfrastructureAddButton = false;
  private Double firstSliceAmount;
  private Double secondSliceAmount;
  private List<UnlockRequestHistoryDto> unlockRequestHistory;

  public FtiGrantDto(FtiGrantDto grantDto) {
    this.id = grantDto.id;
    this.investmentPlan = grantDto.investmentPlan;
    this.financialPlan = grantDto.financialPlan;
    this.promoter = grantDto.promoter;
    this.project = grantDto.project;
    this.amount = grantDto.amount;
    this.benefitName = grantDto.benefitName;
    this.status = grantDto.status;
    this.unlockRequestHistory = grantDto.unlockRequestHistory;
  }
}
