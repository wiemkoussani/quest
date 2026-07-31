package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.enumerations.DatePeriodEnum;
import com.africinvest.erp.enumerations.MonthEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.PeriodTypeEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.exportExcelCSV.IMetricTemplateExportUtilsService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MetricTemplateExportUtilsServiceImpl implements IMetricTemplateExportUtilsService {

  public static final List<String> YEAR_TYPE = new ArrayList<String>() {
    {
      add("Calendar Year");
      add("Fiscal Year");
    }
  };

  public static final List<String> QUARTERS = new ArrayList<String>() {
    {
      add("1Q");
      add("2Q");
      add("3Q");
      add("4Q");
    }
  };

  public static final List<String> HALF_YEARS = new ArrayList<String>() {
    {
      add("1H");
      add("2H");
    }
  };
  public static final List<String> ANNUAL = new ArrayList<String>() {
    {
      add("1Y");
    }
  };


  private final CompanyRepository companyRepository;


  private final IParameterService parameterService;

  @Override
  public Map<String, List<String>> generateCompanyAndIdentifierParams() {
    Map<String, List<String>> paramsMap = new HashMap<String, List<String>>();
    List<String> datePeriods = new ArrayList<>();
    List<String> scenarios = new ArrayList<>();
    List<String> periodTypes = new ArrayList<>();
    List<String> months = new ArrayList<>();
    paramsMap.put("company", companyRepository.findAllShortNames());
    for (DatePeriodEnum datePeriodEnum : DatePeriodEnum.values()) {
      datePeriods.add(datePeriodEnum.toString().charAt(0)
          + datePeriodEnum.toString().substring(1).replace("_", " ").toLowerCase());
    }
    paramsMap.put("Date/Period", datePeriods);
    for (OrderedParameterDto param : parameterService.getOrderedCollectionByType(
        ParameterTypeEnum.DELIVERABLE_SCENARIO)) {
      scenarios.add(param.getValue());
    }
    paramsMap.put("Scenario", scenarios);
    paramsMap.put("Year Type", YEAR_TYPE);
    for (PeriodTypeEnum periodTypeEnum : PeriodTypeEnum.values()) {
      periodTypes.add(periodTypeEnum.toString().charAt(0)
          + periodTypeEnum.toString().substring(1).replace("_", " ").toLowerCase());
    }
    paramsMap.put("Period Type", periodTypes);
    for (MonthEnum monthEnum : MonthEnum.values()) {
      months.add(
          monthEnum.toString().charAt(0) + monthEnum.toString().substring(1).replace("_", " ")
              .toLowerCase());
    }
    paramsMap.put("Month", months);
    paramsMap.put("Quarter", QUARTERS);
    paramsMap.put("Half year", HALF_YEARS);
    paramsMap.put("Annual", ANNUAL);
    return paramsMap;
  }

}
