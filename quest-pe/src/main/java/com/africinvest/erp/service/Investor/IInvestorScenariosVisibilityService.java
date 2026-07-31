package com.africinvest.erp.service.Investor;

import com.africinvest.erp.dto.deliverables.ScenariosVisibilityParams;

public interface IInvestorScenariosVisibilityService {
  ScenariosVisibilityParams saveScenariosVisibility(ScenariosVisibilityParams selectedScenarios);

  ScenariosVisibilityParams getScenariosVisibility();
}
