package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.domain.deliverable.CrossFormula;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.dto.deliverables.CrossFormulaInputsDomain;
import com.africinvest.erp.dto.deliverables.CrossFormulaValueReqDto;
import com.africinvest.erp.enumerations.PeriodEnum;
import com.africinvest.erp.enumerations.PeriodTypeEnum;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.service.Deliverables.ICrossFormulaPeriodUtilsService;
import com.africinvest.erp.service.Deliverables.ICrossFormulaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CrossFormulaServiceImpl implements ICrossFormulaService {

  public static final int MONTHS_IN_A_YEAR = 12;
  public static final int QUARTERS_IN_YEAR = 4;
  public static final int YEAR_DIVISOR = 2;
  public static final int OFFSET_VALUE = -9876;
  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;

  private final ICrossFormulaPeriodUtilsService crossFormulaPeriodUtilsService;


  @Override
  public List<MetricTemplateInstance> findYearlyInputs(CrossFormulaValueReqDto req,
      CrossFormula crossFormula) {
    int currentYear;
    if (req.getPeriod() != null) {
      currentYear = req.getPeriod().getYear();
    } else {
      currentYear = crossFormulaPeriodUtilsService
          .getCurrentYearFromClientPeriod(req.getMetricTemplateInstanceId());
    }
    List<MetricTemplateInstance> metricTemplateInstanceList;
    if ((crossFormula.getScenario() == null) && (crossFormula.getPeriodicity() == null)) {
      metricTemplateInstanceList = metricTemplateInstanceRepository.findYearlyByCrossFormula(
          crossFormula.getTemplate().getId(), req.getCompanyId(), crossFormula.getMetricKey(),
          currentYear - crossFormula.getYearStart(), currentYear + crossFormula.getYearEnd());
    } else if (crossFormula.getScenario() == null) {
      metricTemplateInstanceList = metricTemplateInstanceRepository.findYearlyByCrossFormula(
          crossFormula.getTemplate().getId(), req.getCompanyId(),
          toPeriodType(crossFormula.getPeriodicity()),
          crossFormula.getMetricKey(), currentYear - crossFormula.getYearStart(),
          currentYear + crossFormula.getYearEnd());

    } else if (crossFormula.getPeriodicity() == null) {
      metricTemplateInstanceList = metricTemplateInstanceRepository.findYearlyByCrossFormula(
          crossFormula.getTemplate().getId(), req.getCompanyId(),
          crossFormula.getScenario().getId(),
          crossFormula.getMetricKey(), currentYear - crossFormula.getYearStart(),
          currentYear + crossFormula.getYearEnd());

    } else {
      metricTemplateInstanceList = metricTemplateInstanceRepository.findYearlyByCrossFormula(
          crossFormula.getTemplate().getId(), req.getCompanyId(),
          crossFormula.getScenario().getId(),
          toPeriodType(crossFormula.getPeriodicity()), crossFormula.getMetricKey(),
          currentYear - crossFormula.getYearStart(), currentYear + crossFormula.getYearEnd());
    }
    return metricTemplateInstanceList;
  }

  @Override
  public List<MetricTemplateInstance> findInputsByPeriodValues(CrossFormulaValueReqDto req,
      CrossFormula crossFormula,
      CrossFormulaInputsDomain domain) {
    List<MetricTemplateInstance> metricTemplateInstanceList;
    if (domain.getRightPeriodValues().isEmpty()) {
      domain.getRightPeriodValues().add("NULL");
    }
    if (domain.getLeftPeriodValues().isEmpty()) {
      domain.getLeftPeriodValues().add("NULL");
    }
    if (domain.getMidYear().isEmpty()) {
      domain.getMidYear().add(OFFSET_VALUE);
    }
    if ((crossFormula.getScenario() == null) && (crossFormula.getPeriodicity() == null)) {
      if (domain.getMidYear().isEmpty()) {
        metricTemplateInstanceList = metricTemplateInstanceRepository.findByCrossFormulaAndPeriodValues(
            crossFormula.getTemplate().getId(), req.getCompanyId(), crossFormula.getMetricKey(),
            domain.getLeftYear(), domain.getLeftPeriodValues(), domain.getRightYear(),
            domain.getRightPeriodValues());
      } else {
        metricTemplateInstanceList = metricTemplateInstanceRepository.findByCrossFormulaAndPeriodValues(
            crossFormula.getTemplate().getId(), req.getCompanyId(), crossFormula.getMetricKey(),
            domain.getLeftYear(), domain.getLeftPeriodValues(), domain.getRightYear(),
            domain.getRightPeriodValues(), domain.getMidYear());
      }
    } else if (crossFormula.getScenario() == null) {
      if (domain.getMidYear().isEmpty()) {
        metricTemplateInstanceList = metricTemplateInstanceRepository.findByCrossFormulaAndPeriodValues(
            crossFormula.getTemplate().getId(), req.getCompanyId(),
            toPeriodType(crossFormula.getPeriodicity()), crossFormula.getMetricKey(),
            domain.getLeftYear(),
            domain.getLeftPeriodValues(), domain.getRightYear(), domain.getRightPeriodValues());
      } else {
        metricTemplateInstanceList = metricTemplateInstanceRepository.findByCrossFormulaAndPeriodValues(
            crossFormula.getTemplate().getId(), req.getCompanyId(),
            toPeriodType(crossFormula.getPeriodicity()), crossFormula.getMetricKey(),
            domain.getLeftYear(),
            domain.getLeftPeriodValues(), domain.getRightYear(), domain.getRightPeriodValues(),
            domain.getMidYear());
      }
    } else if (crossFormula.getPeriodicity() == null) {
      assert domain != null;
      if (domain.getMidYear().isEmpty()) {
        metricTemplateInstanceList = metricTemplateInstanceRepository.findByCrossFormulaAndPeriodValues(
            crossFormula.getTemplate().getId(), req.getCompanyId(),
            crossFormula.getScenario().getId(),
            crossFormula.getMetricKey(), domain.getLeftYear(), domain.getLeftPeriodValues(),
            domain.getRightYear(), domain.getRightPeriodValues());
      } else {
        metricTemplateInstanceList = metricTemplateInstanceRepository.findByCrossFormulaAndPeriodValues(
            crossFormula.getTemplate().getId(), req.getCompanyId(),
            crossFormula.getScenario().getId(),
            crossFormula.getMetricKey(), domain.getLeftYear(), domain.getLeftPeriodValues(),
            domain.getRightYear(), domain.getRightPeriodValues(), domain.getMidYear());
      }
    } else {
      if (domain.getMidYear().isEmpty()) {
        metricTemplateInstanceList = metricTemplateInstanceRepository.findByCrossFormulaAndPeriodValues(
            crossFormula.getTemplate().getId(), req.getCompanyId(),
            crossFormula.getScenario().getId(),
            toPeriodType(crossFormula.getPeriodicity()), crossFormula.getMetricKey(),
            domain.getLeftYear(),
            domain.getLeftPeriodValues(), domain.getRightYear(), domain.getRightPeriodValues());
      } else {
        metricTemplateInstanceList = metricTemplateInstanceRepository.findByCrossFormulaAndPeriodValues(
            crossFormula.getTemplate().getId(), req.getCompanyId(),
            crossFormula.getScenario().getId(),
            toPeriodType(crossFormula.getPeriodicity()), crossFormula.getMetricKey(),
            domain.getLeftYear(),
            domain.getLeftPeriodValues(), domain.getRightYear(), domain.getRightPeriodValues(),
            domain.getMidYear());
      }
    }
    return metricTemplateInstanceList;
  }

  @Override
  public CrossFormulaInputsDomain extractMonthlyDomain(CrossFormulaValueReqDto req,
      CrossFormula crossFormula) {
    String currentMonth = crossFormulaPeriodUtilsService
        .getCurrentMonthFromClientPeriod(req.getMetricTemplateInstanceId());
    int currentYear = crossFormulaPeriodUtilsService
        .getCurrentYearFromClientPeriod(req.getMetricTemplateInstanceId());
    int leftYear = (currentYear - crossFormula.getYearStart() / MONTHS_IN_A_YEAR);
    int rightYear = (currentYear + crossFormula.getYearStart() / MONTHS_IN_A_YEAR);
    CrossFormulaInputsDomain domain = new CrossFormulaInputsDomain();
    domain.setYears(leftYear, rightYear);
    domain.setLeftPeriodValues(
        crossFormulaPeriodUtilsService.calculateLeftMonths(currentMonth, currentYear,
            crossFormula, leftYear == rightYear));
    domain.setRightPeriodValues(
        crossFormulaPeriodUtilsService.calculateRightMonths(currentMonth, currentYear,
            crossFormula, leftYear == rightYear));
    return domain;
  }

  @Override
  public CrossFormulaInputsDomain extractQuarterlyDomain(CrossFormulaValueReqDto req,
      CrossFormula crossFormula) {
    String currentQuarter = crossFormulaPeriodUtilsService
        .getCurrentQuarterFromClientPeriod(req.getMetricTemplateInstanceId());
    int currentYear = crossFormulaPeriodUtilsService
        .getCurrentYearFromClientPeriod(req.getMetricTemplateInstanceId());
    int leftYear = (currentYear - crossFormula.getYearStart() / QUARTERS_IN_YEAR);
    int rightYear = (currentYear + crossFormula.getYearStart() / QUARTERS_IN_YEAR);
    CrossFormulaInputsDomain domain = new CrossFormulaInputsDomain();
    domain.setYears(leftYear, rightYear);
    domain.setLeftPeriodValues(
        crossFormulaPeriodUtilsService.calculateLeftQuarters(currentQuarter, currentYear,
            crossFormula, leftYear == rightYear));
    domain.setRightPeriodValues(
        crossFormulaPeriodUtilsService.calculateRightQuarters(currentQuarter, currentYear,
            crossFormula, leftYear == rightYear));
    return domain;
  }

  @Override
  public CrossFormulaInputsDomain extractHalfYearlyDomain(CrossFormulaValueReqDto req,
      CrossFormula crossFormula) {
    String currentHalfYear = crossFormulaPeriodUtilsService
        .getCurrentHalfYearFromClientPeriod(req.getMetricTemplateInstanceId());
    int currentYear = crossFormulaPeriodUtilsService
        .getCurrentYearFromClientPeriod(req.getMetricTemplateInstanceId());
    int leftYear = (currentYear - crossFormula.getYearStart() / YEAR_DIVISOR);
    int rightYear = (currentYear + crossFormula.getYearStart() / YEAR_DIVISOR);
    CrossFormulaInputsDomain domain = new CrossFormulaInputsDomain();
    domain.setYears(leftYear, rightYear);
    domain.setLeftPeriodValues(
        crossFormulaPeriodUtilsService.calculateLeftHalfYears(currentHalfYear, currentYear,
            crossFormula, leftYear == rightYear));
    domain.setRightPeriodValues(
        crossFormulaPeriodUtilsService.calculateRightHalfYears(currentHalfYear, currentYear,
            crossFormula, leftYear == rightYear));
    return domain;
  }

  private PeriodTypeEnum toPeriodType(PeriodEnum periodicity) {
    switch (periodicity) {
      case ANNUAL:
        return com.africinvest.erp.enumerations.PeriodTypeEnum.ANNUAL;

      case HALF_YEARLY:
        return com.africinvest.erp.enumerations.PeriodTypeEnum.HALF_YEAR;

      case MONTHLY:
        return com.africinvest.erp.enumerations.PeriodTypeEnum.MONTH;

      case QUARTERLY:
        return com.africinvest.erp.enumerations.PeriodTypeEnum.QUARTER;
      default:
        return null;
    }
  }
}
