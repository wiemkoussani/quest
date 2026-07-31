package com.africinvest.erp.service.Workflow;

import com.africinvest.erp.domain.deal.DynamicLifeCycle;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.exception.CustomWorkflowNotFoundException;
import com.africinvest.erp.exception.DeplicateStatusLabelException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface IWorkflowService {

  CustomWorkflowDto saveCustomWorkflow(CustomWorkflowDto customWorkflowDtoReq)
      throws DeplicateStatusLabelException;

  void updateWorkflowDefinitionVersionName(Long workflowDefinitionId, String version);

  WorkflowDefinitionDto getLastDefinitionByCustomWorkflow(Long customWorkflowId);

  ResultListWrapper<CustomWorkflowDto> getCustomWorkflowPage(int pageIndex, int itemPerPage);

  WorkflowVersionDto getLastWorkflowDefinitionIdByCustomWorkflow(Long customWorkflowId);

  List<CustomWorkflowDto> getAllCustomWorkflow();

  //to fix missed follow-on config
  void checkMissedFollowOnConfigForUsedWorkflowDefinition();

  CustomWorkflowDto getLastUsedCustomWorkflow() throws CustomWorkflowNotFoundException;

  @SuppressWarnings("Duplicates")
  @Transactional
  List<Status> getPipelineStatusFromWorkflowId(Long workflowDefinitionId);


  @SuppressWarnings("Duplicates")
  List<Status> getAllPipelineStatus();

  List<WorkflowDefinitionDto> getAllUsedWorkflowDefinition();

  @SuppressWarnings("Duplicates")
  List<Status> getAllPipelineStatusExcludeDeadStatus();

  @SuppressWarnings("Duplicates")
  List<Status> getAllPortfolioStatus();

  @Transactional
  List<Status> getPortfolioStatusListByWorkflowDefinitionId(Long workflowDefinitionId);

  @SuppressWarnings("Duplicates")
  List<Status> getAllPortfolioAndExitedStatus();

  List<Status> getAllExitedStatus();

  List<Status> getPortfolioOrExitedStatus(String type);

  boolean hasCompleteDefinition(WorkflowDefinition workflowDefinition);

  @Transactional
  WorkflowDefinition getLastUsedWorkflowDefinition() throws WorkflowDefinitionNotFoundException;

  List<StatusDto> getNeighborsStatus(DynamicLifeCycle dynamicLifeCycle);

  @SuppressWarnings("Duplicates")
  @Transactional
  FollowOnConfiguration saveFollowOnConfiguration(Long customWorkflowId,
      FollowOnConfiguration followOnConfiguration);

  @Transactional
  FollowOnConfiguration getFollowOnConfiguration(Long customWorkflowId);

  FollowOnWorkflowParameters getFollowOnConfigurationParameters(Long customWorkflowId);

  CustomWorkflowDto getCustomWorkflowByCompanyProfile(Long companyId);

  List<Status> getAllDeadStatus();

  boolean checkWorkflowNameExistence(String name);

  void deleteWorkflowById(Long id);
}
