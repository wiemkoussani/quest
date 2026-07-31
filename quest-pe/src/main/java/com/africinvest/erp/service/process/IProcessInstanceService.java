package com.africinvest.erp.service.process;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.workflow.ObsoleteParametersDto;
import com.africinvest.erp.dto.workflow.ProcessInstanceContextDto;
import com.africinvest.erp.dto.workflow.ProcessInstanceDto;
import com.africinvest.erp.dto.workflow.ProcessLaunchedInstanceDto;
import com.africinvest.erp.exception.RoleNotFoundException;
import java.util.List;
import java.util.Set;
import org.springframework.transaction.annotation.Transactional;

public interface IProcessInstanceService {

  boolean isUploadedArtifact(ProcessInstanceReachedArtifact aReachedArtifact);

  @Transactional
  void pauseProcessInstance(Long processInstanceId, boolean amendationContext);

  @Transactional
  void resumeProcessInstance(Long processInstanceId);

  @Transactional
  void killProcessInstance(Long processInstanceId);


  ProcessInstanceDto saveProcessInstance(ProcessInstanceContextDto processInstanceContextDto)
      throws RoleNotFoundException;

  Set<TeamMember> extractMissingRoles(List<TeamMember> filledRoles,
      List<TeamMember> allRequiredRoles);


  ProcessLaunchedInstanceDto getProcessLaunchedInstanceByMandatoryFieldsFormTask(Long id);

  ProcessLaunchedInstanceDto getProcessLaunchedInstanceByChecklistTask(Long id);

  ProcessLaunchedInstanceDto getProcessLaunchedInstanceByValidationFieldsFormTask(Long id);

  ProcessLaunchedInstanceDto getProcessLaunchedInstanceByValidationChecklistTask(Long id);


  ProcessLaunchedInstanceDto getProcessLaunchedInstance(Long id);


  ProcessLaunchedInstanceDto getProcessLaunchedInstanceByValidationTask(Long id);

  ProcessLaunchedInstanceDto getProcessLaunchedInstanceByValidationStepTask(Long id);

  void launchFirstSteps(ProcessInstance processInstance, Deal deal);

  ProcessInstance createProcessInstance(Deal deal, ProcessDefinition processDefinition);

  ObsoleteParametersDto getProcessInstanceObsoleteParameters(Long id);


  void killReachedStepAndProcess(
      List<ProcessInstanceReachedStep> processInstanceReachedSteps);
}
