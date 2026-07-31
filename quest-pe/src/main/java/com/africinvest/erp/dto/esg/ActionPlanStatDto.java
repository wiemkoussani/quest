package com.africinvest.erp.dto.esg;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActionPlanStatDto {

  String quarter;
  int closedActions;
  int planifiedActions;
  int remainingActions;
  int theoricCompletionRate;
  int completionRate;

  public ActionPlanStatDto(String quarter, int closedActions, int planifiedActions,
      int remainingActions, int theoricCompetionRate, int completionRate) {
    this.quarter = quarter;
    this.closedActions = closedActions;
    this.planifiedActions = planifiedActions;
    this.remainingActions = remainingActions;
    this.theoricCompletionRate = theoricCompetionRate;
    this.completionRate = completionRate;
  }
}
