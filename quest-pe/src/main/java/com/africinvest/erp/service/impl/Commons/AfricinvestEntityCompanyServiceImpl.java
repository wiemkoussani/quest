package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.service.Commons.IAfricinvestEntityCompanyService;
import com.africinvest.erp.service.Commons.IAfricinvestEntityDealService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AfricinvestEntityCompanyServiceImpl implements IAfricinvestEntityCompanyService {

  private final CompanyRepository companyRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final SessionBean sessionBean;
  private final CompanyMapper companyMapper;
  private final IAfricinvestEntityDealService africinvestEntityDealService;

  @Override
  public List<CompanyDto> getCompaniesByDealWithActiveFundCashflowAccess(Long fundId) {
    return getDealWithActiveFundCashflowAccess(fundId).stream().map(Deal::getCompany)
        .map(companyMapper::companyToCompanyDto).collect(Collectors.toList());
  }

  @Override
  public List<Deal> getDealWithActiveFundCashflowAccess(Long fundId) {
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(
            AccessRightsStaticSectionEnum.PIPELINE_INVESTMENT_CASHFLOW),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_INVESTMENT_CASHFLOW));

    return africinvestEntityDealService.getDealsWithActiveAccess(fundId, accessRightsDealSpecification).stream()
        .collect(Collectors.toList());
  }


  @Override
  public List<Deal> getDealWithActiveValuationAccess(Long fundId) {
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(
            AccessRightsStaticSectionEnum.PIPELINE_VALUATION),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_VALUATION));

    return africinvestEntityDealService.getDealsWithActiveAccess(fundId, accessRightsDealSpecification).stream()
        .collect(Collectors.toList());
  }


  @Override
  public List<AfricinvestEntityDto> getCompaniesByDealWithActiveFeesAccess(Long fundId) {
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(
            AccessRightsStaticSectionEnum.PIPELINE_FEES),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_FEES));

    return africinvestEntityDealService.getDealsWithActiveAccess(fundId, accessRightsDealSpecification).stream().map(Deal::getCompany)
        .map(africinvestEntityMapper::africinvestEntityToAfricinvestEntityDto).collect(Collectors.toList());
  }

  @Override
  public List<AfricinvestEntityDto> getCompaniesByDealWithActiveLoanAccess(Long fundId) {
    return geDealWithActiveLoanAccess(fundId).stream().map(Deal::getCompany)
        .map(africinvestEntityMapper::africinvestEntityToAfricinvestEntityDto).collect(Collectors.toList());
  }

  @Override
  public List<Deal> geDealWithActiveLoanAccess(Long fundId) {
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(
            AccessRightsStaticSectionEnum.PIPELINE_LOANS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_LOANS));

    return africinvestEntityDealService.getDealsWithActiveAccess(fundId, accessRightsDealSpecification);
  }

  @Override
  public List<AfricinvestEntityDto> getCompaniesByDealWithActiveReceivableAccess(Long fundId) {
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(
            AccessRightsStaticSectionEnum.PIPELINE_ALERTS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_ALERTS));

    return africinvestEntityDealService.getDealsWithActiveAccess(fundId, accessRightsDealSpecification).stream().map(Deal::getCompany)
        .map(africinvestEntityMapper::africinvestEntityToAfricinvestEntityDto).collect(Collectors.toList());
  }

  @Override
  public boolean isCompanyAndFundWithActiveFundCashflowAccess(Long fundId, Long companyId) {
    return getCompaniesByDealWithActiveFundCashflowAccess(fundId).stream().map(CompanyDto::getId).collect(Collectors.toSet())
        .contains(companyId);
  }

  @Override
  public List<AfricinvestEntityDto> getInPortfolioDealCompanies(String word) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<Company> companies = companyRepository.findInPortfolioDealCompanies(word);
    companies.forEach(c -> result.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(c)));
    return result;
  }


}
