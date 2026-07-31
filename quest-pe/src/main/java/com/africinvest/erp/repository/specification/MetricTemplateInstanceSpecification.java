package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.PeriodTypeEnum;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsMetricTemplateInstanceSpecification;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class MetricTemplateInstanceSpecification implements FilterSpecification<MetricTemplateInstance> {

  private List<Long> companies = new ArrayList<>();
  private List<Long> templates = new ArrayList<>();
  private List<String> identifiers = new ArrayList<>();
  private List<Long> scenarios = new ArrayList<>();
  private List<Integer> years = new ArrayList<>();
  private List<PeriodTypeEnum> periodicity = new ArrayList<>();
  private String category;
  private AccessRightsDealSpecification accessRightsDealSpecificationImpactDataRelated;
  private AccessRightsDealSpecification accessRightsDealSpecificationFinancialRelated;
  private AccessRightsDealSpecification accessRightsDealSpecificationMetricsRelated;
  private List<Long> categories = new ArrayList<>();

  public MetricTemplateInstanceSpecification() {
    this.companies = new ArrayList<>();
    this.templates = new ArrayList<>();
    this.identifiers = new ArrayList<>();
    this.scenarios = new ArrayList<>();
    this.years = new ArrayList<>();
    this.periodicity = new ArrayList<>();
    this.categories = new ArrayList<>();
  }

  public MetricTemplateInstanceSpecification(List<Long> companies, String category, List<Long> templates, List<String> identifiers,
      List<Long> scenarios, List<Integer> years, List<PeriodTypeEnum> periodicity) {
    this.companies = companies;
    this.category = category;
    this.templates = templates;
    this.identifiers = identifiers;
    this.scenarios = scenarios;
    this.years = years;
    this.periodicity = periodicity;
  }

  public MetricTemplateInstanceSpecification(List<Long> companies, String category, List<Long> templates, List<String> identifiers,
      List<Long> scenarios, List<Integer> years, List<PeriodTypeEnum> periodicity,
      AccessRightsDealSpecification accessRightsDealSpecificationImpactDataRelated,
      AccessRightsDealSpecification accessRightsDealSpecificationFinancialRelated,
      AccessRightsDealSpecification accessRightsDealSpecificationMetricsRelated) {
    this.companies = companies;
    this.templates = templates;
    this.identifiers = identifiers;
    this.scenarios = scenarios;
    this.years = years;
    this.periodicity = periodicity;
    this.category = category;
    this.accessRightsDealSpecificationImpactDataRelated = accessRightsDealSpecificationImpactDataRelated;
    this.accessRightsDealSpecificationFinancialRelated = accessRightsDealSpecificationFinancialRelated;
    this.accessRightsDealSpecificationMetricsRelated = accessRightsDealSpecificationMetricsRelated;
  }

  public MetricTemplateInstanceSpecification(List<Long> companies, String category, List<Long> templates, List<String> identifiers,
      List<Long> scenarios, List<Integer> years, List<PeriodTypeEnum> periodicity,
      AccessRightsDealSpecification accessRightsDealSpecificationImpactDataRelated,
      AccessRightsDealSpecification accessRightsDealSpecificationFinancialRelated,
      AccessRightsDealSpecification accessRightsDealSpecificationMetricsRelated,
      List<Long> categories) {
    this.companies = companies;
    this.templates = templates;
    this.identifiers = identifiers;
    this.scenarios = scenarios;
    this.years = years;
    this.periodicity = periodicity;
    this.category = category;
    this.accessRightsDealSpecificationImpactDataRelated = accessRightsDealSpecificationImpactDataRelated;
    this.accessRightsDealSpecificationFinancialRelated = accessRightsDealSpecificationFinancialRelated;
    this.accessRightsDealSpecificationMetricsRelated = accessRightsDealSpecificationMetricsRelated;
    this.categories = categories;
  }

  @Override
  public Predicate toFilterPredicate(Root<MetricTemplateInstance> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> filterPredicateList = new ArrayList<Predicate>();
    if (!companies.isEmpty()) {
      Join<MetricTemplateInstance, Company> company = root.join("company");
      filterPredicateList.add(company.get("id").in(companies));
    }
    if (!categories.isEmpty()) {
      Join<MetricTemplateInstance, Parameter> metricParameters = root.join("categoryParam");
      filterPredicateList.add(metricParameters.get("id").in(categories));
    }
    if (category != null && !category.equals("null")) {
      Join<MetricTemplateInstance, Parameter> metricParameters = root.join("categoryParam");
      filterPredicateList.add(builder.equal(metricParameters.get("value"), category));
    }
    if (!templates.isEmpty()) {
      Join<MetricTemplateInstance, Template> metricTemplates = root.join("template");
      filterPredicateList.add(metricTemplates.get("id").in(templates));
    }
    if (!identifiers.isEmpty()) {
      filterPredicateList.add(root.get("period").get("identifier").in(identifiers));
    }
    if (!scenarios.isEmpty()) {
      filterPredicateList.add(root.get("period").get("scenario").get("id").in(scenarios));
    }
    if (!years.isEmpty()) {
      filterPredicateList.add(root.get("period").get("year").in(years));
    }
    if (!periodicity.isEmpty()) {
      filterPredicateList.add(root.get("period").<PeriodTypeEnum>get("periodType").in(periodicity));
    }
    if (accessRightsDealSpecificationImpactDataRelated != null) {
      AccessRightsMetricTemplateInstanceSpecification accessRightsSpecification = new AccessRightsMetricTemplateInstanceSpecification(
          accessRightsDealSpecificationImpactDataRelated, accessRightsDealSpecificationFinancialRelated,
          accessRightsDealSpecificationMetricsRelated);
      Predicate accessRights = accessRightsSpecification.toPredicate(root, query, builder);
      filterPredicateList.add(accessRights);
    }
    Predicate filterPredicate = builder.and(filterPredicateList.toArray(new Predicate[0]));
    return filterPredicate;
  }

}
