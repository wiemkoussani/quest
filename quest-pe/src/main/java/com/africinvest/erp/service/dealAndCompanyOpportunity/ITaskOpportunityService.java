package com.africinvest.erp.service.dealAndCompanyOpportunity;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.parameter.EntityConfiguration;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.task.EvaluationOrRejectionTaskOpportunityDto;
import com.africinvest.erp.dto.task.TaskOpportunityDto;
import com.africinvest.erp.dto.task.TaskValidationHistoryDto;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.taskOpportunity.TaskOpportunityAlreadyValidatedException;
import com.africinvest.erp.exception.taskOpportunity.TaskOpportunityNotFoundException;

public interface ITaskOpportunityService {
  void validateOpportunity(TaskOpportunityDto opportunity, DealOpportunity dealOpportunity)
      throws WorkflowDefinitionIsNotComplete, GlobalFundException, IllegalStatementException, WorkflowDefinitionNotFoundException, FundNotFoundException;

  void rejectOpportunity(EvaluationOrRejectionTaskOpportunityDto rejectionTaskOpportunityDto);

  void sendEvaluation(EvaluationOrRejectionTaskOpportunityDto evaluationTaskOpportunityDto) throws TaskOpportunityNotFoundException, TaskOpportunityAlreadyValidatedException;

  void updateTasksOpportunities(EntityConfiguration entityConfiguration);

  ResultListWrapper<TaskValidationHistoryDto> getTaskValidationHistory(int page, int itemPerPage);

  void updateDynamicMainTerms(DealOpportunity dealOpportunity, Deal deal);
}
