package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.deal.DealDto;
import com.africinvest.erp.agentic.model.deal.DealWorkflowDetailsWrapperModelDTO;
import com.africinvest.erp.dto.deal.DealWorkfowDetailsDto;
import com.africinvest.erp.dto.task.TaskOpportunityDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.service.impl.Deal.DealWorkflowServiceImpl.WorkflowData;
import java.util.List;

public interface IDealWorkflowService {

  public List<DealWorkfowDetailsDto> getDealWorkflowDetails(Long dealId, boolean validated)
      throws DealNotFoundException;

  WorkflowData getWorkflowData(CompanyDealTeamWrapperDto companyAndDeal, DealDto dealDto, Deal deal)
      throws WorkflowDefinitionNotFoundException;

  WorkflowData getWorkflowData(TaskOpportunityDto opportunity, Deal deal)
      throws WorkflowDefinitionNotFoundException;
  DealWorkflowDetailsWrapperModelDTO getWorkflowDetails(Long dealId) ;

}
