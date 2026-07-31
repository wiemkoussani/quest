package com.africinvest.erp.service.impl.Workflow;

import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.erp.service.Workflow.IWorkflowUtilService;
import org.springframework.stereotype.Service;

@Service
public class IWorkflowUtilServiceImpl implements IWorkflowUtilService {

  private final WorkflowDefinitionRepository workflowDefinitionRepository;
  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  public IWorkflowUtilServiceImpl(
      WorkflowDefinitionRepository workflowDefinitionRepository,
      WorkflowDefinitionMapper workflowDefinitionMapper
  ) {
    this.workflowDefinitionRepository = workflowDefinitionRepository;
    this.workflowDefinitionMapper = workflowDefinitionMapper;
  }


}
