package com.africinvest.erp.service.questConfig;

import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;

public interface IQuestConfigService {

  boolean isApplicableValue(CalculationKey calculationKeyEnum, CalculationMode calculationModeEnum);

  void updateJsonModesData();

  void updateJsonVisibilityData();

  String getModesJsonData();

  String getModesVisibilityData();
}
