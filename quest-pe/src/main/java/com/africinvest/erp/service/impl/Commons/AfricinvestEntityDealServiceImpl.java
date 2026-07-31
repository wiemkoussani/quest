package com.africinvest.erp.service.impl.Commons;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.DealCompanyMapper;
import com.africinvest.erp.converters.mappers.DealOverviewMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.deal.DealFilterDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.service.Commons.IAfricinvestEntityDealService;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Fund.IPortfolioSpecificationProvider;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.views.DealView;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AfricinvestEntityDealServiceImpl implements IAfricinvestEntityDealService {

  private final AfricinvestEntityRepository africinvestEntityRepository;
  private final DealRepository dealRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final DealOverviewMapper dealOverviewMapper;
  private final IDealService dealService;
  private final IPortfolioSpecificationProvider portfolioSpecificationProvider;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final DealCompanyMapper dealCompanyMapper;
  private final SessionBean sessionBean;
  private final List<String> searchFields = new ArrayList<>(
      Arrays.asList("firstInvestment.investmentEntity.shortName", "company.name", "company.shortName", "currency.name", "subStatus.value",
          "hotDeal.value", "company.office.officeName", "process.currentStatus.name", "company.sectors.genericName",
          "company.country.genericName"));

  @Override
  public List<Deal> getDealsWithActiveAccess(Long fundId, AccessRightsDealSpecification accessRightsDealSpecification) {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    DealFilterDto dealFilterDto = new DealFilterDto();
    if (fundId != null) {
      dealFilterDto.setFunds(new ArrayList<>(Collections.singletonList(fundId)));
    }
    Specification<Deal> pipelineSpecification = getDealSpecification(dealFilterDto, specificationConfig);

    DealPortfolioFilterDto dealPortfolioFilterDto = new DealPortfolioFilterDto();
    if (fundId != null) {
      AfricinvestEntityDto aeDto = africinvestEntityRepository.findById(fundId)
          .map(africinvestEntityMapper::africinvestEntityToAfricinvestEntityDto).orElse(null);
      dealPortfolioFilterDto.setFund(new ArrayList<>(Collections.singletonList(aeDto)));
    }

    Specification<Deal> inPortfolioSpecification = Specification.where(
        new EntitySpecification<>(portfolioSpecificationProvider.getInPortfolioDealSpecification(dealPortfolioFilterDto, "false", "all",
            new SpecificationConfig()),
            specificationConfig));

    List<Deal> deals = dealRepository.findAll(accessRightsDealSpecification.and(pipelineSpecification.or(inPortfolioSpecification)));

    return deals.stream().filter(deal -> deal.getDynamicLifeCycle().getWorkflowDefinition().getCashflowStatusList()
        .contains(deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus())).collect(Collectors.toList());
  }

  @Override
  public List<Object> getDealGlobalSearch(String searchTerm, boolean includeAccessRights) {
    List<DealNameDto> result = new ArrayList<>();

    SpecificationConfig dealSpecificationConfig = new SpecificationConfig("id", "DESC", "", searchTerm);
    dealSpecificationConfig.setSearchFields(searchFields);

    Specification<Deal> pipelineSpecification = getDealSpecification(new DealFilterDto(), dealSpecificationConfig);
    Specification<Deal> inPortfolioDealSpecification = getDealInPortfolioSpecification(new DealPortfolioFilterDto(),
        dealSpecificationConfig);
    Specification<Deal> dealSpecification = inPortfolioDealSpecification.or(pipelineSpecification);

    if (includeAccessRights) {
      AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
          accessRightsDefaultService.getPermissionType(AccessRightsModuleEnum.PIPELINE, PrivilegeLevelsConstants.LIST_ACCESS),
          accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(), PrivilegeLevelsConstants.LIST_ACCESS,
              AccessRightsModuleEnum.PIPELINE));
      dealSpecification = dealSpecification.and(accessRightsDealSpecification);
    }

    PageRequest page = PageRequest.of(0, Integer.MAX_VALUE);
    List<DealView> deals = dealService.getDealViewsByIdIn(dealSpecification, page);
    deals.forEach(deal -> result.add(dealCompanyMapper.dealViewToDealNameDto(deal)));
    return result.stream().map(dealNameDto -> (Object) dealNameDto).collect(Collectors.toList());
  }

  public Specification<Deal> getDealSpecification(DealFilterDto filter, SpecificationConfig specificationConfig) {
    Specification<Deal> specification = Specification.where(
        new EntitySpecification<>(dealService.getDealSpecification(filter, "all", "false"), specificationConfig));
    return specification;
  }

  public Specification<Deal> getDealInPortfolioSpecification(DealPortfolioFilterDto filter, SpecificationConfig specificationConfig) {
    Specification<Deal> specification = Specification.where(
        new EntitySpecification<>(
            portfolioSpecificationProvider.getInPortfolioDealSpecification(filter, "false", "all", specificationConfig),
            specificationConfig));
    return specification;
  }


}
