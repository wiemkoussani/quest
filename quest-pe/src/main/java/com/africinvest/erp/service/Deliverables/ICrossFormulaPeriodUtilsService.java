package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.deliverable.CrossFormula;
import java.util.List;

public interface ICrossFormulaPeriodUtilsService {

  String getCurrentMonthFromClientPeriod(Long metricTemplateInstanceId);

  int getCurrentYearFromClientPeriod(Long metricTemplateInstanceId);

  List<String> calculateLeftMonths(String currentMonth, int currentYear, CrossFormula crossFormula,
      boolean intervalInOneYear);

  List<String> calculateRightMonths(String currentMonth, int currentYear, CrossFormula crossFormula,
      boolean intervalInOneYear);

  String getCurrentQuarterFromClientPeriod(Long metricTemplateInstanceId);

  List<String> calculateLeftQuarters(String currentQuarter, int currentYear,
      CrossFormula crossFormula,
      boolean intervalInOneYear);

  List<String> calculateRightQuarters(String currentQuarter, int currentYear,
      CrossFormula crossFormula,
      boolean intervalInOneYear);

  String getCurrentHalfYearFromClientPeriod(Long metricTemplateInstanceId);

  List<String> calculateLeftHalfYears(String currentHalfYear, int currentYear,
      CrossFormula crossFormula,
      boolean intervalInOneYear);

  List<String> calculateRightHalfYears(String currentHalfYear, int currentYear,
      CrossFormula crossFormula,
      boolean intervalInOneYear);
}
