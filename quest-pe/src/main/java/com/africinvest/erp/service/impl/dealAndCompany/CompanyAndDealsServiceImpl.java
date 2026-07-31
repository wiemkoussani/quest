package com.africinvest.erp.service.impl.dealAndCompany;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.DealMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.deal.DealDto;
import com.africinvest.erp.dto.task.TaskOpportunityDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Deal.IFollowOnDealService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.dealAndCompany.ICompanyAndDealsService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import com.africinvest.erp.threads.roleBasedAccessManagement.DynamicDealTeamRoleCreationTask;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyAndDealsServiceImpl implements ICompanyAndDealsService {

  private final DealMapper dealMapper;
  private final CompanyMapper companyMapper;
  private final IRoleBasedAccessManagementService roleBasedAccessManagementService;
  private final IDealService dealService;
  private final IFollowOnDealService followOnDealService;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  ;


  @SuppressWarnings("Duplicates")
  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public CompanyDealTeamWrapperDto saveCompanyAndDeal(CompanyDealTeamWrapperDto companyAndDeal)
      throws WorkflowDefinitionIsNotComplete, GlobalFundException, IllegalStatementException, WorkflowDefinitionNotFoundException, FundNotFoundException {
    Deal deal = this.saveCompanyAndDealAndReturnEntity(companyAndDeal);
    Company company = deal.getCompany();
    CompanyDealTeamWrapperDto companyAndDealDto = new CompanyDealTeamWrapperDto();
    companyAndDealDto.setDeal(dealMapper.dealToDealDto(deal));
    companyAndDealDto.setCompany(companyMapper.companyToCompanyDto(company));
    return companyAndDealDto;
  }


  @SuppressWarnings("Duplicates")
  @Override
  @Transactional
  public Deal saveCompanyAndDealAndReturnEntity(CompanyDealTeamWrapperDto companyAndDeal)
      throws WorkflowDefinitionIsNotComplete, GlobalFundException, IllegalStatementException, WorkflowDefinitionNotFoundException, FundNotFoundException {
    DealDto dealDto = companyAndDeal.getDeal();
    Deal deal = null;
    if (dealDto.getInvestmentType() != null && dealDto.getInvestmentType().getInvestmentType()
        .equals(DealTypeEnum.FOLLOWONINV)) {
      deal = followOnDealService.saveFollowOnDeal(companyAndDeal);
    } else {
      deal = dealService.saveNewDeal(companyAndDeal);
      DynamicDealTeamRoleCreationTask dealTeamCreationTask = new DynamicDealTeamRoleCreationTask(
          deal, roleBasedAccessManagementService);
      Thread dealTeamCreationThread = new Thread(dealTeamCreationTask);
      dealTeamCreationThread.run();
    }
    accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.PIPELINE, deal.getId());
    return deal;
  }

  @Override
  @Transactional
  public Deal saveCompanyAndDealAndReturnEntity(TaskOpportunityDto opportunity)
      throws WorkflowDefinitionIsNotComplete, GlobalFundException, IllegalStatementException, WorkflowDefinitionNotFoundException, FundNotFoundException {
    Deal deal = dealService.saveNewDeal(opportunity);
    DynamicDealTeamRoleCreationTask dealTeamCreationTask = new DynamicDealTeamRoleCreationTask(
        deal, roleBasedAccessManagementService);
    Thread dealTeamCreationThread = new Thread(dealTeamCreationTask);
    dealTeamCreationThread.run();

    return deal;
  }

}
