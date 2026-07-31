package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.WorkflowDefinitionIsNotComplete;
import org.springframework.transaction.annotation.Transactional;

public interface IFollowOnDealService {

  @Transactional
  Deal saveFollowOnDeal(CompanyDealTeamWrapperDto companyAndDeal)
      throws IllegalStatementException, WorkflowDefinitionIsNotComplete;
}
