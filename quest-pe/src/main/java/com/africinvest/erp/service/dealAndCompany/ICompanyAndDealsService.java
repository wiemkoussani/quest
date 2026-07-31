package com.africinvest.erp.service.dealAndCompany;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.task.TaskOpportunityDto;
import com.africinvest.erp.exception.*;

public interface ICompanyAndDealsService {

  public CompanyDealTeamWrapperDto saveCompanyAndDeal(CompanyDealTeamWrapperDto companyAndDeal)
      throws WorkflowDefinitionIsNotComplete, GlobalFundException, IllegalStatementException, WorkflowDefinitionNotFoundException, FundNotFoundException;

  Deal saveCompanyAndDealAndReturnEntity(CompanyDealTeamWrapperDto companyAndDeal)
      throws WorkflowDefinitionIsNotComplete, GlobalFundException, IllegalStatementException, WorkflowDefinitionNotFoundException, FundNotFoundException;

  Deal saveCompanyAndDealAndReturnEntity(TaskOpportunityDto opportunity)
      throws WorkflowDefinitionIsNotComplete, GlobalFundException, IllegalStatementException, WorkflowDefinitionNotFoundException, FundNotFoundException;

}
