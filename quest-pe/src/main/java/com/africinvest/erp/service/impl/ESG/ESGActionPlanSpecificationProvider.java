package com.africinvest.erp.service.impl.ESG;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.deal.DealFilterDto;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.esg.ESGActionPlanFilterDto;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.specification.ActionPlanSpecification;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.ESG.IESGActionPlanSpecificationProvider;
import com.africinvest.erp.service.Fund.IPortfolioSpecificationProvider;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.utils.SpecificationUtilsService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ESGActionPlanSpecificationProvider implements IESGActionPlanSpecificationProvider {

  private final SessionBean sessionBean;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final IPortfolioSpecificationProvider portfolioSpecificationProvider;
  private final IDealService dealService;
  private final SpecificationUtilsService specificationUtilsService;

  private final List<String> searchFields =
      new ArrayList<>(
          Arrays.asList(
              "finding",
              "company.shortName",
              "concernedCountry.name",
              "deliverable",
              "standardPerformance.value",
              "correctiveAction",
              "severity.value",
              "progress",
              "completionIndicator.value"));

  @Override
  public ActionPlanSpecification getActionPlanSpecification(
      ESGActionPlanFilterDto filter, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(searchFields);
    List<Long> locationFilter = specificationUtilsService.getSectorFilter(filter.getCountries());

    AccessRightsDealSpecification accessRightsDealSpecificationValueCreationPlanRelated = new AccessRightsDealSpecification(
        sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(
            AccessRightsStaticSectionEnum.PIPELINE_VALUE_CREATION_PLAN),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_VALUE_CREATION_PLAN));

    AccessRightsDealSpecification accessRightsDealSpecificationEsgRelated = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(
            AccessRightsStaticSectionEnum.PIPELINE_ESG),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_ESG));

    return new ActionPlanSpecification(
        filter.getCompanies(),
        filter.getFunds(),
        filter.getSeverityList(),
        filter.getCompletionIndicatorList(),
        locationFilter,
        filter.getDealId(),
        filter.getPlanCategoryEnumType(),
        filter.getActionPlanCategories(),
        dealService.getDealSpecification(new DealFilterDto(), "all", "false"),
        portfolioSpecificationProvider.getInPortfolioDealSpecification(new DealPortfolioFilterDto(), "false", "all",
            new SpecificationConfig()),
        accessRightsDealSpecificationValueCreationPlanRelated,
        accessRightsDealSpecificationEsgRelated
    );
  }
}
