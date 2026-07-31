package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealCompanyOverviewDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.workflow.WorkflowDefinitionDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FillFieldsFormProcessTaskBodyDto {

  private Long id;
  private Long processInstanceId;

  private Long reachedStepId;
  private String dealName;
  private String processName;
  private String processDescription;
  private String stepName;
  private int currentStepRank;
  private int totalProcessStep;
  private String stepDescription;
  private String reasonOfRejection;

  private WorkflowDefinitionDto workflowDefinitionDto;

  private DealCompanyOverviewDto dealCompanyOverviewDto;
  private DealDetailsDto dealDetailsDto;
  private CompanyDetailsDto companyDetailsDto;

}
