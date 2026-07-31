package com.africinvest.erp.dto.task;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidationStepTaskBodyDto {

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

}
