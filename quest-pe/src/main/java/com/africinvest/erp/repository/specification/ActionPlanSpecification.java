package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.esg.ActionPlanCategoryParameter;
import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ActionPlanCategoryEnum;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsActionPlanSpecification;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ActionPlanSpecification implements FilterSpecification<ESGActionPlan> {

  private List<Long> company;
  private List<Long> funds;
  private List<Long> severity;
  private List<Long> completion;
  private List<Long> locations;
  private Long dealId;
  private List<ActionPlanCategoryEnum> planCategoryEnumType;
  private List<Long> actionPlanCategories;
  private DealSpecification dealSpecification;
  private InPortfolioDealSpecification inPortfolioSpecification;
  private AccessRightsDealSpecification accessRightsDealSpecificationValueCreationPlanRelated;
  private AccessRightsDealSpecification accessRightsDealSpecificationEsgRelated;

  @Override
  public Predicate toFilterPredicate(Root<ESGActionPlan> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (!company.isEmpty()) {
      Join<ESGActionPlan, Company> companies = root.join("company");
      predicateList.add(companies.get("id").in(company));
    }
    if (!funds.isEmpty()) {
      Join<ESGActionPlan, Company> companies = root.join("company");
      Join<Company, Deal> deal = companies.join("deals");
      Join<Deal, InvestmentEntity> invest = deal.join("firstInvestment");
      Join<InvestmentEntity, Fund> fund = invest.join("investmentEntity");
      predicateList.add(fund.get("id").in(funds));
    }
    if (!severity.isEmpty()) {
      Join<ESGActionPlan, Parameter> severities = root.join("severity");
      predicateList.add(severities.get("id").in(severity));
    }
    if (!completion.isEmpty()) {
      Join<ESGActionPlan, Parameter> completions = root.join("completionIndicator");
      predicateList.add(completions.get("id").in(completion));
    }
    if (!locations.isEmpty()) {
      Join<ESGActionPlan, Location> country = root.join("concernedCountry");
      predicateList.add(country.get("id").in(locations));
    }
    if (dealId != null) {
      Join<ESGActionPlan, Company> company = root.join("company");
      Join<Company, Deal> targetDeal = company.join("deals");
      predicateList.add(builder.equal(targetDeal.get("id"), dealId));
    }

    if (!planCategoryEnumType.isEmpty()) {
      Join<ESGActionPlan, ActionPlanCategoryParameter> category = root.join("actionPlanCategory");
      predicateList.add(category.get("actionPlanCategoryEnum").in(planCategoryEnumType));
    }

    if (!actionPlanCategories.isEmpty()) {
      Join<ESGActionPlan, ActionPlanCategoryParameter> category = root.join("actionPlanCategory");
      predicateList.add(category.get("id").in(actionPlanCategories));
    }

    AccessRightsActionPlanSpecification accessRightsActionPlanSpecificationValueCreationPlanRelated = new AccessRightsActionPlanSpecification(
        accessRightsDealSpecificationValueCreationPlanRelated, dealSpecification, inPortfolioSpecification);
    Predicate accessRightsPredicateValueCreationPlanRelated = accessRightsActionPlanSpecificationValueCreationPlanRelated.toPredicate(root,
        query, builder);

    AccessRightsActionPlanSpecification accessRightsActionPlanSpecificationESGRelated = new AccessRightsActionPlanSpecification(
        accessRightsDealSpecificationEsgRelated, dealSpecification, inPortfolioSpecification);
    Predicate accessRightsPredicateESGRelated = accessRightsActionPlanSpecificationESGRelated.toPredicate(root, query, builder);

    Join<ESGActionPlan, ActionPlanCategoryParameter> categoryESG = root.join("actionPlanCategory");
    Predicate categroyESGPredicate = builder.equal(categoryESG.get("actionPlanCategoryEnum"), ActionPlanCategoryEnum.ESG);

    Predicate accessRightsPredicate = builder.or(accessRightsPredicateValueCreationPlanRelated,
        builder.and(accessRightsPredicateESGRelated, categroyESGPredicate));
    predicateList.add(accessRightsPredicate);

    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
