package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.converters.mappers.CrossFormulaMapper;
import com.africinvest.erp.domain.deliverable.CrossFormula;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.enumerations.DatePeriodEnum;
import com.africinvest.erp.enumerations.MonthEnum;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.service.Deliverables.ICrossFormulaPeriodUtilsService;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CrossFormulaPeriodUtilsServiceImpl implements ICrossFormulaPeriodUtilsService {

  public static final int MONTHS_IN_YEAR = 12;
  public static final int FIXED_MONTHS_COUNT = 11;
  public static final int QUARTERS_PER_YEAR = 4;
  public static final int QUARTER_OFFSET_LIMIT = 3;
  public static final int HALF_YEAR_INTERVAL = 2;
  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;

  private final CrossFormulaMapper crossFormulaMapper;


  @Override
  public String getCurrentQuarterFromClientPeriod(Long metricTemplateInstanceId) {
    MetricTemplateInstance client = metricTemplateInstanceRepository.findById(
        metricTemplateInstanceId).orElse(null);
    if (client.getPeriod().getPeriodOrDate().equals(DatePeriodEnum.PERIOD)) {
      switch (client.getPeriod().getPeriodType()) {
        case MONTH:
          String month = client.getPeriod().getValue();
          return crossFormulaMapper.monthToQuarter(month);
        case HALF_YEAR:
          if (client.getPeriod().getValue().equals("1H")) {
            return "2Q";
          } else if (client.getPeriod().getValue().equals("2H")) {
            return "4Q";
          }
          break;
        case QUARTER:
          return client.getPeriod().getValue();
        case ANNUAL:
          return "4Q";
        default: {
          System.out.println("Unsupported period type !");
          break;
        }
      }
    } else if (client.getPeriod().getPeriodOrDate().equals(DatePeriodEnum.DATE)) {
      Date date = client.getDate();
      LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
      return crossFormulaMapper.monthToQuarter(MonthEnum.values()[localDate.getMonthValue() - 1]);
    }
    return null;
  }

  @Override
  public String getCurrentMonthFromClientPeriod(Long metricTemplateInstanceId) {
    MetricTemplateInstance client = metricTemplateInstanceRepository.findById(
        metricTemplateInstanceId).orElse(null);
    if (client.getPeriod().getPeriodOrDate().equals(DatePeriodEnum.PERIOD)) {
      switch (client.getPeriod().getPeriodType()) {
        case MONTH:
          return client.getPeriod().getValue();
        case HALF_YEAR:
          if (client.getPeriod().getValue().equals("1H")) {
            return MonthEnum.JUNE.toString();
          } else if (client.getPeriod().getValue().equals("2H")) {
            return MonthEnum.DECEMBER.toString();
          }
          break;
        case QUARTER:
          String quarter = client.getPeriod().getValue();
          return crossFormulaMapper.quarterToMonth(quarter);
        case ANNUAL:
          return MonthEnum.DECEMBER.toString();
        default:
          System.out.println("Unsupported period type !");
      }
    } else if (client.getPeriod().getPeriodOrDate().equals(DatePeriodEnum.DATE)) {
      return crossFormulaMapper.dateToMonth(client);
    }
    return null;
  }

  @Override
  public String getCurrentHalfYearFromClientPeriod(Long metricTemplateInstanceId) {
    MetricTemplateInstance client = metricTemplateInstanceRepository.findById(
        metricTemplateInstanceId).orElse(null);
    if (client.getPeriod().getPeriodOrDate().equals(DatePeriodEnum.PERIOD)) {
      switch (client.getPeriod().getPeriodType()) {
        case MONTH:
          String month = client.getPeriod().getValue();
          return crossFormulaMapper.quarterToHalfYear(crossFormulaMapper.monthToQuarter(month));
        case HALF_YEAR:
          return client.getPeriod().getValue();
        case QUARTER:
          String quarter = client.getPeriod().getValue();
          return crossFormulaMapper.quarterToHalfYear(quarter);
        case ANNUAL:
          return "2H";
      }
    } else if (client.getPeriod().getPeriodOrDate().equals(DatePeriodEnum.DATE)) {
      Date date = client.getDate();
      LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
      return crossFormulaMapper
          .quarterToHalfYear(
              crossFormulaMapper.monthToQuarter(MonthEnum.values()[localDate.getMonthValue() - 1]));
    }
    return null;
  }

  @Override
  public int getCurrentYearFromClientPeriod(Long metricTemplateInstanceId) {
    MetricTemplateInstance client = metricTemplateInstanceRepository.findById(
        metricTemplateInstanceId).orElse(null);
    if (client.getPeriod().getYear() != null) {
      return client.getPeriod().getYear();
    } else {
      LocalDate localDate = client.getDate().toInstant().atZone(ZoneId.systemDefault())
          .toLocalDate();
      return localDate.getYear();
    }
  }

  @Override
  public List<String> calculateLeftMonths(String currentMonth, int currentYear,
      CrossFormula crossFormula,
      boolean intervalInOneYear) {
    List<String> result = new ArrayList<>();
    int indexLeftMonth = (MonthEnum.valueOf(currentMonth.toUpperCase()).ordinal()
        - (crossFormula.getYearStart() % MONTHS_IN_YEAR)) % MONTHS_IN_YEAR;
    if (indexLeftMonth < 0) {
      indexLeftMonth += MONTHS_IN_YEAR;
    }
    int limit = (intervalInOneYear) ? MonthEnum.valueOf(currentMonth.toUpperCase()).ordinal() : FIXED_MONTHS_COUNT;
    for (int i = indexLeftMonth; i <= limit; i++) {
      result.add(MonthEnum.values()[i].toString());
    }
    return result;
  }

  @Override
  public List<String> calculateRightMonths(String currentMonth, int currentYear,
      CrossFormula crossFormula,
      boolean intervalInOneYear) {
    List<String> result = new ArrayList<>();
    int indexRightMonth =
        (MonthEnum.valueOf(currentMonth.toUpperCase()).ordinal() + crossFormula.getYearEnd())
            % MONTHS_IN_YEAR;
    int limit = (intervalInOneYear) ? indexRightMonth : FIXED_MONTHS_COUNT;
    for (int i = MonthEnum.valueOf(currentMonth.toUpperCase()).ordinal(); i <= limit; i++) {
      result.add(MonthEnum.values()[i].toString());
    }
    return result;
  }

  @Override
  public List<String> calculateLeftQuarters(String currentQuarter, int currentYear,
      CrossFormula crossFormula,
      boolean intervalInOneYear) {
    List<String> result = new ArrayList<>();
    int indexLeftQuarter =
        (crossFormulaMapper.quarterToInt(currentQuarter) - (crossFormula.getYearStart() % QUARTERS_PER_YEAR)) % QUARTERS_PER_YEAR;
    int limit = (intervalInOneYear) ? crossFormulaMapper.quarterToInt(currentQuarter) : QUARTER_OFFSET_LIMIT;
    if (indexLeftQuarter < 0) {
      indexLeftQuarter += QUARTERS_PER_YEAR;
    }
    for (int i = indexLeftQuarter; i <= limit; i++) {
      result.add(crossFormulaMapper.intToQuarter(i));
    }
    return result;
  }

  @Override
  public List<String> calculateRightQuarters(String currentQuarter, int currentYear,
      CrossFormula crossFormula,
      boolean intervalInOneYear) {
    List<String> result = new ArrayList<>();
    int indexRightQuarter =
        (crossFormulaMapper.quarterToInt(currentQuarter) + crossFormula.getYearEnd()) % QUARTERS_PER_YEAR;
    int limit = (intervalInOneYear) ? indexRightQuarter : FIXED_MONTHS_COUNT;
    for (int i = crossFormulaMapper.quarterToInt(currentQuarter); i <= limit; i++) {
      result.add(crossFormulaMapper.intToQuarter(i));
    }
    return result;
  }

  @Override
  public List<String> calculateLeftHalfYears(String currentHalfYear, int currentYear,
      CrossFormula crossFormula,
      boolean intervalInOneYear) {
    List<String> result = new ArrayList<>();
    int indexLeftHalfYear =
        (crossFormulaMapper.halfYearToInt(currentHalfYear) - (crossFormula.getYearStart() % HALF_YEAR_INTERVAL)) % HALF_YEAR_INTERVAL;
    int limit = (intervalInOneYear) ? crossFormulaMapper.quarterToInt(currentHalfYear) : 1;
    if (indexLeftHalfYear < 0) {
      indexLeftHalfYear += HALF_YEAR_INTERVAL;
    }
    for (int i = indexLeftHalfYear; i <= limit; i++) {
      result.add(crossFormulaMapper.intToHalfYear(i));
    }
    return result;
  }

  @Override
  public List<String> calculateRightHalfYears(String currentHalfYear, int currentYear,
      CrossFormula crossFormula,
      boolean intervalInOneYear) {
    List<String> result = new ArrayList<>();
    int indexRightHalfYear =
        (crossFormulaMapper.halfYearToInt(currentHalfYear) + crossFormula.getYearEnd()) % HALF_YEAR_INTERVAL;
    int limit = (intervalInOneYear) ? indexRightHalfYear : 1;
    for (int i = crossFormulaMapper.quarterToInt(currentHalfYear); i <= limit; i++) {
      result.add(crossFormulaMapper.intToHalfYear(i));
    }
    return result;
  }
}
