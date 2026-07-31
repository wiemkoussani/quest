package com.africinvest.erp.service.impl.checklist;

import com.africinvest.erp.converters.mappers.CustomChecklistMapper;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.checklist.BriefChecklistInstanceDto;
import com.africinvest.erp.dto.checklist.ChecklistInstanceDto;
import com.africinvest.erp.enumerations.StepTypeEnum;
import com.africinvest.erp.repository.workflow.ChecklistInstanceRepository;
import com.africinvest.erp.repository.workflow.CustomChecklistRepository;
import com.africinvest.erp.repository.workflow.WorkflowInstanceRepository;
import com.africinvest.erp.service.checklist.IChecklistInstanceService;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChecklistInstanceServiceImpl implements IChecklistInstanceService {

  private final CustomChecklistRepository customChecklistRepository;
  private final ChecklistInstanceRepository checklistInstanceRepository;
  private final CustomChecklistMapper customChecklistMapper;
  private final WorkflowInstanceRepository workflowInstanceRepository;

  @Override
  public Set<ChecklistInstance> getWorkflowDefinitionChecklistInstances(WorkflowDefinition workflowDefinition) {
    Set<ChecklistInstance> checklistInstanceList = new HashSet<>();

    List<TransitionItem> transitionItemList = workflowDefinition.getTransitionSnapshot().getTransitionItemList();
    for (TransitionItem transitionItem : transitionItemList) {
      //Retrieve the checklist-instance from the transition-item.
      ChecklistInstance checklistInstance = transitionItem.getChecklistInstance();
      if (checklistInstance != null) {
        checklistInstanceList.add(checklistInstance);
      }

      //Retrieve the list of checklist-instance from the process definition and its CHECKLIST steps.
      ProcessDefinition processDefinition = transitionItem.getProcessDefinition();
      if (processDefinition == null) {
        continue;
      }
      processDefinition.getSteps().stream().filter(stepDef -> stepDef.getType().equals(StepTypeEnum.CHECKLIST)).forEach(checklistStep -> {
        ChecklistInstance processChecklistInstance = checklistStep.getProcessChecklistDefinition().getChecklistInstance();

        if (processChecklistInstance != null) {
          checklistInstanceList.add(processChecklistInstance);
        }
      });
    }
    return checklistInstanceList;
  }

  @Override
  @Transactional
  public ChecklistInstanceDto saveChecklistInstance(ChecklistInstanceDto checklistInstanceDto) {
    this.customChecklistRepository.save(customChecklistMapper.customChecklistDtoToCustomChecklist(
            checklistInstanceDto.getChecklistMetaData()
        )
    );
    ChecklistInstance checklistInstance =
        customChecklistMapper.checklistInstanceDtoToChecklistInstance(checklistInstanceDto);

    if (checklistInstance.getId() == null) {
      final Date creationDate = new Date();
      checklistInstance.setCreationTime(creationDate);
    }
    this.checklistInstanceRepository.save(checklistInstance);

    return customChecklistMapper.checklistInstanceToChecklistInstanceDto(checklistInstance);
  }

  @Override
  public ChecklistInstanceDto getChecklistInstance(Long id) {
    return
        customChecklistMapper.checklistInstanceToChecklistInstanceDto(
            this.checklistInstanceRepository.findByCustomChecklist_IdOrderByCreationTimeDesc(id)
                .get(0));
  }

  @Override
  public List<BriefChecklistInstanceDto> getBriefChecklistInstanceListByWorkflowInstance(Long id) {
    WorkflowInstance workflowInstance = workflowInstanceRepository.findById(id).get();
    Set<ChecklistInstance> checklistInstances = workflowInstance.getChecklists().stream()
        .map(ChecklistData::getChecklistInstance).collect(Collectors.toSet());
    WorkflowDefinition workflowDefinition = workflowInstance.getDynamicLifeCycle().getWorkflowDefinition();
    checklistInstances.addAll(getWorkflowDefinitionChecklistInstances(workflowDefinition));
    return checklistInstances.stream()
        .map(customChecklistMapper::checklistInstanceToBriefChecklistInstanceDto).toList();
  }


}
