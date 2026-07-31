package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.DatePeriodFilter;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.enumerations.DatePeriodEnum;
import com.africinvest.erp.enumerations.PeriodDateTypeEnum;
import com.africinvest.erp.enumerations.PeriodTypeEnum;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;

@SuppressWarnings("unused")
public class MetricTemplateInstanceRepositoryImpl implements
    MetricTemplateInstanceRepositoryCustom {

  @PersistenceContext
  EntityManager entityManager;

  public static final int MAX_UNSELECTED_PERIOD_TYPES = 4;

  @Override
  public ResultListWrapper<MetricTemplateInstance> fetchByCompanyAndPeriodAndMetricsByTemplateInstance(
      List<Long> companyIdList, DatePeriodFilter datePeriodFilter,
      List<Long> templateInstanceIdList) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    CriteriaQuery<MetricTemplateInstance> criteriaQuery = criteriaBuilder.createQuery(
        MetricTemplateInstance.class);
    Root<MetricTemplateInstance> metricTemplateInstanceRoot = criteriaQuery.from(
        MetricTemplateInstance.class);
    List<Predicate> predicateList = new ArrayList<>();
    if (!companyIdList.isEmpty()) {
      Join<MetricTemplateInstance, Company> companyJoin = metricTemplateInstanceRoot.join(
          "company");
      predicateList.add(companyJoin.get("id").in(companyIdList));
    }
    if (!templateInstanceIdList.isEmpty()) {
      Join<MetricTemplateInstance, TemplateInstance> templateInstanceJoin = metricTemplateInstanceRoot
          .join("templateInstance");
      predicateList.add(templateInstanceJoin.get("id").in(templateInstanceIdList));
    }
    List<Long> selectedScenariosId = new ArrayList<>();
    for (OrderedParameterDto scenario : datePeriodFilter.getSelectedScenarios()) {
      selectedScenariosId.add(scenario.getId());
    }
    if (!datePeriodFilter.getSelectedScenarios().isEmpty()) {
      predicateList
          .add(metricTemplateInstanceRoot.get("period").get("scenario").get("id")
              .in(selectedScenariosId));
    }
    if (!datePeriodFilter.getSelectedPeriodType().isEmpty()) {
      Set<DatePeriodEnum> selectedDatePeriodEnum = new HashSet<>();
      Set<PeriodTypeEnum> unSelectedPeriodTypeEnum = new HashSet<>();
      unSelectedPeriodTypeEnum.add(PeriodTypeEnum.MONTH);
      unSelectedPeriodTypeEnum.add(PeriodTypeEnum.QUARTER);
      unSelectedPeriodTypeEnum.add(PeriodTypeEnum.HALF_YEAR);
      unSelectedPeriodTypeEnum.add(PeriodTypeEnum.ANNUAL);
      for (PeriodDateTypeEnum periodDateTypeEnum : datePeriodFilter.getSelectedPeriodType()) {
        if (periodDateTypeEnum == PeriodDateTypeEnum.DATES) {
          selectedDatePeriodEnum.add(DatePeriodEnum.DATE);
          continue;
        }
        if (periodDateTypeEnum == PeriodDateTypeEnum.ANNUALLY) {
          selectedDatePeriodEnum.add(DatePeriodEnum.PERIOD);
          unSelectedPeriodTypeEnum.remove(PeriodTypeEnum.ANNUAL);
          continue;
        }
        if (periodDateTypeEnum == PeriodDateTypeEnum.HALF_YEARLY) {
          selectedDatePeriodEnum.add(DatePeriodEnum.PERIOD);
          unSelectedPeriodTypeEnum.remove(PeriodTypeEnum.HALF_YEAR);
          continue;
        }
        if (periodDateTypeEnum == PeriodDateTypeEnum.QUARTERLY) {
          selectedDatePeriodEnum.add(DatePeriodEnum.PERIOD);
          unSelectedPeriodTypeEnum.remove(PeriodTypeEnum.QUARTER);
          continue;
        }
        if (periodDateTypeEnum == PeriodDateTypeEnum.MONTHLY) {
          selectedDatePeriodEnum.add(DatePeriodEnum.PERIOD);
          unSelectedPeriodTypeEnum.remove(PeriodTypeEnum.MONTH);
        }
      }
      predicateList.add(metricTemplateInstanceRoot.get("period").<DatePeriodEnum>get("periodOrDate")
          .in(selectedDatePeriodEnum));
      if (!unSelectedPeriodTypeEnum.isEmpty() && unSelectedPeriodTypeEnum.size() < MAX_UNSELECTED_PERIOD_TYPES) {
        predicateList.add(metricTemplateInstanceRoot.get("period").<PeriodTypeEnum>get("periodType")
            .in(unSelectedPeriodTypeEnum).not());
      }
    }

    Predicate conjuction = criteriaBuilder.and(
        predicateList.toArray(new Predicate[predicateList.size()]));
    List<Predicate> predicates = new ArrayList<>();
    predicates.add(conjuction);

    criteriaQuery.where(predicates.toArray(new Predicate[0]));
    TypedQuery<MetricTemplateInstance> typedQuery = entityManager.createQuery(criteriaQuery);
    List<MetricTemplateInstance> result = typedQuery.getResultList();

    return new ResultListWrapper<>((long) result.size(), result);
  }
}
