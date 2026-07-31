package com.africinvest.erp.service.impl.process;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.ProcessDefinitionMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.specification.ProcessDefinitionSpecification;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.Workflow.ITransitionWorkflowService;
import com.africinvest.erp.service.process.IProcessBuilderService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProcessBuilderServiceImpl implements IProcessBuilderService {

  private final ProcessDefinitionRepository processDefinitionRepository;

  private final ProcessInstanceRepository processInstanceRepository;

  private final ProcessStepDefinitionRepository processStepDefinitionRepository;

  private final ProcessArtifactDefinitionRepository processArtifactDefinitionRepository;

  private final ProcessDefinitionMapper processDefinitionMapper;


  private final ITransitionWorkflowService transitionWorkflowService;

  private final DealRepository dealRepository;

  private final CustomWorkflowRepository customWorkflowRepository;

  private final ProcessMandatoryFieldsDefinitionRepository processMandatoryFieldsDefinitionRepository;

  private final ProcessChecklistDefinitionRepository processChecklistDefinitionRepository;

  @Override
  @Transactional
  public ProcessDefinitionDto saveProcessDefinition(ProcessDefinitionDto processDefinitionReq) {
    ProcessDefinition processDefinition = processDefinitionMapper.processDefinitionDtoToProcessDefinition(
        processDefinitionReq);

    processDefinitionRepository.save(processDefinition);
    List<ProcessStepDefinition> stepsDef = (List<ProcessStepDefinition>) processStepDefinitionRepository.saveAll(
        processDefinition.getSteps());
    for (ProcessStepDefinition stepDefinition : stepsDef) {
      if (stepDefinition.getProcessMandatoryFieldsDefinition() != null) {
        stepDefinition.getProcessMandatoryFieldsDefinition()
            .setProcessStepDefinition(stepDefinition);
        processMandatoryFieldsDefinitionRepository.save(
            stepDefinition.getProcessMandatoryFieldsDefinition());
      }
      if (stepDefinition.getProcessChecklistDefinition() != null) {
        stepDefinition.getProcessChecklistDefinition().setProcessStepDefinition(stepDefinition);
        processChecklistDefinitionRepository.save(stepDefinition.getProcessChecklistDefinition());

      }
    }
    List<ProcessArtifactDefinition> allArtifacts = new ArrayList<>();
    for (ProcessStepDefinition processStepDefinition : processDefinition.getSteps()) {
      allArtifacts.addAll(processStepDefinition.getProcessArtifactDefinitions());
    }

    processArtifactDefinitionRepository.saveAll(allArtifacts);
    Map<ObsoleteStepDto, ProcessStepDefinition> obsoleteDtoToStep = createObsoleteStepMap(
        processDefinition);
    Map<ObsoleteArtifactDto, ProcessArtifactDefinition> obsoleteDtoToArtifact = createObsoleteArtifactMap(
        processDefinition);

    saveObsoletes(processDefinition, processDefinitionReq, obsoleteDtoToStep,
        obsoleteDtoToArtifact);
    updateNextStepDefinitions(stepsDef, processDefinitionReq);
    return processDefinitionMapper.processDefinitionToProcessDefinitionDto(processDefinition);
  }

  List<ProcessStepDefinition> getStepDefinition(List<ProcessStepDefinition> stepsDef,
      List<Integer> ranks) {
    List<ProcessStepDefinition> result = new ArrayList<>();
    for (ProcessStepDefinition stepDefinition : stepsDef) {
      for (int rank : ranks) {
        if (stepDefinition.getRank() == rank) {
          result.add(stepDefinition);
        }
      }
    }
    return result;
  }

  @Override
  @Transactional
  public ProcessDefinitionDto updateProcessDefinition(ProcessDefinitionDto processDefinitionReq) {
    ProcessDefinitionDto result;
    ProcessDefinition processDefinition = processDefinitionMapper.processDefinitionDtoToProcessDefinition(
        processDefinitionReq);
    Long lastVersionId = processDefinitionReq.getId();
    ProcessDefinition processDefinitionToUpdate = processDefinitionRepository.findById(
        lastVersionId).orElse(null);
    processDefinitionToUpdate.setAuditField(!processDefinitionToUpdate.isAuditField());
    List<ProcessInstance> processInstanceList = processInstanceRepository
        .findByProcessDefinition(processDefinitionToUpdate.getId());
    updateStepsNames(processDefinitionToUpdate, processDefinition);
    if (processInstanceList.isEmpty()) {
      result = updateExistentDefinition(processDefinitionReq, processDefinition,
          processDefinitionToUpdate);
    } else {
      result = softDeleteExistentDefinitionAndCreateNewOne(processDefinitionReq,
          processDefinitionToUpdate);
      updateWorkflowTransitions(lastVersionId, result);
    }
    return result;
  }

  private void updateWorkflowTransitions(Long lastVersionId, ProcessDefinitionDto result) {
    transitionWorkflowService.switchPlannedProcess(lastVersionId, result);
  }

  private ProcessDefinitionDto softDeleteExistentDefinitionAndCreateNewOne(
      ProcessDefinitionDto processDefinitionReq,
      ProcessDefinition processDefinitionToUpdate) {
    ProcessDefinitionDto result;
    processDefinitionToUpdate.setActive(false);
    processDefinitionRepository.save(processDefinitionToUpdate);
    processDefinitionReq.setId(null);
    for (ProcessStepDto aStepReq : processDefinitionReq.getProcessStepList()) {
      aStepReq.setId(null);
      for (ArtifactDto anArtifactReq : aStepReq.getArtifacts()) {
        anArtifactReq.setId(null);
      }
      if (aStepReq.getProcessMandatoryFieldsDefinition() != null) {
        aStepReq.getProcessMandatoryFieldsDefinition().setId(null);
      }

      if (aStepReq.getProcessChecklistDefinitionDto() != null) {
        aStepReq.getProcessChecklistDefinitionDto().setId(null);
      }

    }
    processDefinitionReq.getPreviousVersions()
        .add(processDefinitionMapper.processDefinitionToProcessDefinitionDto(processDefinitionToUpdate));
    result = saveProcessDefinition(processDefinitionReq);
    return result;
  }

  private ProcessDefinitionDto updateExistentDefinition(ProcessDefinitionDto processDefinitionReq,
      ProcessDefinition processDefinition, ProcessDefinition processDefinitionToUpdate) {
    ProcessDefinitionDto result;
    List<ProcessStepDefinition> processStepDefinitionListToUpdate = processDefinitionToUpdate.getSteps();
    List<ProcessStepDefinition> processStepDefinitionList = processDefinition.getSteps();
    List<ProcessArtifactDefinition> processArtifactDefinitionListToUpdate = new ArrayList<>();
    List<ProcessArtifactDefinition> processArtifactDefinitionList = new ArrayList<>();
    List<ProcessMandatoryFieldsDefinition> processMandatoryFieldsDefinitionToUpdate = new ArrayList<>();
    List<ProcessMandatoryFieldsDefinition> processMandatoryFieldsDefinitionList = new ArrayList<>();

    List<ProcessChecklistDefinition> processChecklistDefinitionToUpdate = new ArrayList<>();
    List<ProcessChecklistDefinition> processChecklistDefinitionList = new ArrayList<>();

    List<ProcessArtifactDefinition> allArtifacts = new ArrayList<>();
    processDefinitionToUpdate.setName(processDefinition.getName());
    processDefinitionToUpdate.setWorkflow(processDefinition.getWorkflow());
    processDefinitionToUpdate.setDescription(processDefinition.getDescription());
    List<ProcessStepDefinition> stepsToRemove = new ArrayList<>();
    for (ProcessStepDefinition processStepDefinition : processStepDefinitionListToUpdate) {
      processArtifactDefinitionListToUpdate.addAll(processStepDefinition.getProcessArtifactDefinitions());
      if (processStepDefinition.getProcessMandatoryFieldsDefinition() != null) {
        processMandatoryFieldsDefinitionToUpdate.add(processStepDefinition.getProcessMandatoryFieldsDefinition());
      }
      if (processStepDefinition.getProcessChecklistDefinition() != null) {
        processChecklistDefinitionToUpdate.add(processStepDefinition.getProcessChecklistDefinition());
      }
      if (!processStepDefinitionList.contains(processStepDefinition)) {
        processStepDefinitionRepository.delete(processStepDefinition);
        stepsToRemove.add(processStepDefinition);
      }
    }
    for (ProcessStepDefinition stepDefinition : processDefinition.getSteps()) {
      if (stepDefinition.getProcessMandatoryFieldsDefinition() != null) {
        stepDefinition.getProcessMandatoryFieldsDefinition().setProcessStepDefinition(stepDefinition);
        processMandatoryFieldsDefinitionRepository.save(stepDefinition.getProcessMandatoryFieldsDefinition());
      }
      if (stepDefinition.getProcessChecklistDefinition() != null) {
        stepDefinition.getProcessChecklistDefinition().setProcessStepDefinition(stepDefinition);
        processChecklistDefinitionRepository.save(stepDefinition.getProcessChecklistDefinition());
      }
    }
    processDefinitionRepository.save(processDefinitionToUpdate);

    for (ProcessStepDefinition processStepDefinition : processStepDefinitionList) {
      processArtifactDefinitionList.addAll(processStepDefinition.getProcessArtifactDefinitions());
      if (processStepDefinition.getProcessMandatoryFieldsDefinition() != null) {
        processMandatoryFieldsDefinitionList.add(processStepDefinition.getProcessMandatoryFieldsDefinition());
      }
      if (processStepDefinition.getProcessChecklistDefinition() != null) {
        processChecklistDefinitionList.add(processStepDefinition.getProcessChecklistDefinition());
      }
      processStepDefinitionRepository.save(processStepDefinition);

    }
    processMandatoryFieldsDefinitionRepository.saveAll(processMandatoryFieldsDefinitionList);
    processChecklistDefinitionRepository.saveAll(processChecklistDefinitionList);

    for (ProcessStepDefinition processStepDefinition : processDefinition.getSteps()) {

      allArtifacts.addAll(processStepDefinition.getProcessArtifactDefinitions());
    }
    processArtifactDefinitionRepository.saveAll(allArtifacts);

    deleteOldProcessArtifactDefinition(processArtifactDefinitionListToUpdate, processArtifactDefinitionList);
    deleteOldProcessMandatoryFieldsDefinitions(processMandatoryFieldsDefinitionToUpdate, processMandatoryFieldsDefinitionList);

    deleteOldProcessChecklistDefinitions(processChecklistDefinitionToUpdate, processChecklistDefinitionList);

    Map<ObsoleteStepDto, ProcessStepDefinition> obsoleteDtoToStep = createObsoleteStepMap(processDefinition);
    Map<ObsoleteArtifactDto, ProcessArtifactDefinition> obsoleteDtoToArtifact = createObsoleteArtifactMap(processDefinition);
    saveObsoletes(processDefinition, processDefinitionReq, obsoleteDtoToStep, obsoleteDtoToArtifact);
    updateNextStepDefinitions(processStepDefinitionListToUpdate, processDefinitionReq);
    processStepDefinitionListToUpdate.removeAll(stepsToRemove);
    processStepDefinitionRepository.saveAll(processStepDefinitionListToUpdate);
    processDefinitionToUpdate.setSteps(processStepDefinitionListToUpdate);
    processDefinitionRepository.save(processDefinitionToUpdate);
    result = processDefinitionMapper.processDefinitionToProcessDefinitionDto(processDefinitionToUpdate);
    return result;
  }

  public void deleteOldProcessArtifactDefinition(List<ProcessArtifactDefinition> processArtifactDefinitionListToUpdate,
      List<ProcessArtifactDefinition> processArtifactDefinitionList) {
    for (ProcessArtifactDefinition processArtifactDefinition : processArtifactDefinitionListToUpdate) {
      if (!processArtifactDefinitionList.contains(processArtifactDefinition)) {
        processArtifactDefinitionRepository.delete(processArtifactDefinition);
      }

    }
  }

  private void deleteOldProcessMandatoryFieldsDefinitions(List<ProcessMandatoryFieldsDefinition> processMandatoryFieldsDefinitionToUpdate,
      List<ProcessMandatoryFieldsDefinition> processMandatoryFieldsDefinitionList) {
    for (ProcessMandatoryFieldsDefinition processMandatoryFieldsDef : processMandatoryFieldsDefinitionToUpdate) {
      if (!processMandatoryFieldsDefinitionList.stream().map(ProcessMandatoryFieldsDefinition::getId)
          .collect(Collectors.toList()).contains(processMandatoryFieldsDef.getId())) {
        processMandatoryFieldsDefinitionRepository.delete(processMandatoryFieldsDef);
      }

    }
  }

  public void deleteOldProcessChecklistDefinitions(List<ProcessChecklistDefinition> processChecklistDefinitionToUpdate,
      List<ProcessChecklistDefinition> processChecklistDefinitionList) {
    for (ProcessChecklistDefinition processChecklistDef : processChecklistDefinitionToUpdate) {
      if (!processChecklistDefinitionList.stream().map(ProcessChecklistDefinition::getId)
          .collect(Collectors.toList()).contains(processChecklistDef.getId())) {
        processChecklistDefinitionRepository.delete(processChecklistDef);
      }
    }
  }

  private void updateNextStepDefinitions(
      List<ProcessStepDefinition> processStepDefinitionListToUpdate,
      ProcessDefinitionDto processDefinitionReq) {
    processStepDefinitionListToUpdate.forEach(processStepDefinition ->
        processDefinitionReq.getProcessStepList().forEach(stepDefDto -> {
          if (processStepDefinition.getRank() == stepDefDto.getRank()) {
            processStepDefinition.setNextStepDefinitions(
                getStepDefinition(processStepDefinitionListToUpdate, stepDefDto.getNextStepsRanks()));

          }
        }));
  }

  private void updateStepsNames(ProcessDefinition retrievedProcess, ProcessDefinition reqBody) {
    Map<Long, ProcessStepDefinition> reqStepById = new HashMap<>();
    for (ProcessStepDefinition aStep : reqBody.getSteps()) {
      reqStepById.put(aStep.getId(), aStep);
    }
    for (ProcessStepDefinition retrievedStep : retrievedProcess.getSteps()) {
      ProcessStepDefinition reqStep = reqStepById.get(retrievedStep.getId());
      if (reqStep != null) {
        if (reqStep.getRank() == retrievedStep.getRank()) {
          retrievedStep.setLabel(reqStep.getLabel());
        }
      }
    }
    Map<Integer, String> labelByRank = new HashMap<>();
    for (ProcessStepDefinition aStep : reqBody.getSteps()) {
      labelByRank.put(aStep.getRank(), aStep.getLabel());
    }
    for (ProcessDefinition oldVersion : retrievedProcess.getPreviousVersions()) {
      for (ProcessStepDefinition retrievedOldStep : oldVersion.getSteps()) {
        if (retrievedOldStep != null && labelByRank.get(retrievedOldStep.getRank()) != null) {
          retrievedOldStep.setLabel(labelByRank.get(retrievedOldStep.getRank()));
        }
      }
    }
    processDefinitionRepository.saveAll(retrievedProcess.getPreviousVersions());
  }

  @Override
  @Transactional
  public void removeProcessDefinition(Long id) {
    ProcessDefinition processDefinition = processDefinitionRepository.findById(id).orElse(null);
    processDefinition.setActive(false);
    processDefinitionRepository.save(processDefinition);
    transitionWorkflowService.detachPlannedProcess(id);
  }

  private Map<ObsoleteArtifactDto, ProcessArtifactDefinition> createObsoleteArtifactMap(
      ProcessDefinition processDefinition) {
    Map<ObsoleteArtifactDto, ProcessArtifactDefinition> result = new HashMap<>();
    for (ProcessStepDefinition processStepDefinition : processDefinition.getSteps()) {
      for (ProcessArtifactDefinition processArtifactDefinition : processStepDefinition
          .getProcessArtifactDefinitions()) {
        result.put(
            new ObsoleteArtifactDto(processArtifactDefinition.getLabel(),
                processArtifactDefinition.getProcessStepDefinition().getLabel()),
            processArtifactDefinition);
      }
    }
    return result;
  }

  private Map<ObsoleteStepDto, ProcessStepDefinition> createObsoleteStepMap(
      ProcessDefinition processDefinition) {
    Map<ObsoleteStepDto, ProcessStepDefinition> result = new HashMap<>();
    for (ProcessStepDefinition processStepDefinition : processDefinition.getSteps()) {
      result.put(new ObsoleteStepDto(processStepDefinition.getLabel()), processStepDefinition);
    }
    return result;
  }

  private void saveObsoletes(ProcessDefinition processDefinition,
      ProcessDefinitionDto processDefinitionReq,
      Map<ObsoleteStepDto, ProcessStepDefinition> obsoleteDtoToStep,
      Map<ObsoleteArtifactDto, ProcessArtifactDefinition> obsoleteDtoToArtifact) {
    for (ProcessStepDefinition processStepDefinition : processDefinition.getSteps()) {
      ProcessStepDto processStepDto = processDefinitionReq.findStepByLabel(
          processStepDefinition.getLabel());
      for (ObsoleteArtifactDto obsoleteArtifactDto : processStepDto.getObsoleteArtifacts()) {
        processStepDefinition.addObsoleteArtifacts(obsoleteDtoToArtifact.get(obsoleteArtifactDto));
      }
      for (ObsoleteStepDto obsoleteStepDto : processStepDto.getObsoleteSteps()) {
        processStepDefinition.addObsoleteStep(obsoleteDtoToStep.get(obsoleteStepDto));
      }
    }
    processStepDefinitionRepository.saveAll(processDefinition.getSteps());
  }

  @Override
  public ResultListWrapper<ProcessDefinitionDto> getProcessDefinitionPage(PageRequest pageRequest,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(Arrays.asList("name", "workflow.name", "description"));
    Specification<ProcessDefinition> specifications = Specification.where(
        new EntitySpecification<ProcessDefinition>(new ProcessDefinitionSpecification(),
            specificationConfig));
    Page<ProcessDefinition> retrievedProcessDefinitionPage = processDefinitionRepository.findAll(
        specifications,
        pageRequest);
    List<ProcessDefinitionDto> retrievedProcessDefinitionDtoList = processDefinitionMapper
        .processDefinitionListToProcessDefinitionDtoList(
            retrievedProcessDefinitionPage.getContent());
    Long count = retrievedProcessDefinitionPage.getTotalElements();
    return new ResultListWrapper<>(count, retrievedProcessDefinitionDtoList);
  }

  @Override
  public List<ProcessDefinitionDto> getProcessDefinitionList() {
    List<ProcessDefinition> processDefinitions = processDefinitionRepository.getProcessDefinitionList();
    List<ProcessDefinitionDto> processDefinitionDtoList = new ArrayList<>();
    for (ProcessDefinition process : processDefinitions) {
      processDefinitionDtoList.add(processDefinitionMapper.processDefinitionToProcessDefinitionDto(process));
    }
    return processDefinitionDtoList;
  }

  @Override
  public List<ProcessDefinitionDto> getProcessDefinitionListByDealId(Long id) {
    Deal deal = dealRepository.findById(id).orElse(null);
    CustomWorkflow customWorkflow = deal.getDynamicLifeCycle().getWorkflowDefinition()
        .getCustomWorkflow();
    List<ProcessDefinition> processDefinitions = processDefinitionRepository
        .getActiveProcessDefinitionListByWorkflow(customWorkflow);
    List<ProcessDefinitionDto> processDefinitionDtoList = new ArrayList<>();
    for (ProcessDefinition process : processDefinitions) {
      processDefinitionDtoList.add(processDefinitionMapper.processDefinitionToProcessDefinitionDto(process));
    }
    return processDefinitionDtoList;
  }

  @Override
  public List<ProcessDefinitionDto> getProcessDefinitionListByWorkflowId(Long id) {
    CustomWorkflow customWorkflow = customWorkflowRepository.findById(id).orElseThrow();
    List<ProcessDefinition> processDefinitions = processDefinitionRepository
        .getActiveProcessDefinitionListByWorkflow(customWorkflow);
    List<ProcessDefinitionDto> processDefinitionDtoList = new ArrayList<>();
    for (ProcessDefinition process : processDefinitions) {
      processDefinitionDtoList.add(processDefinitionMapper.processDefinitionToProcessDefinitionDto(process));
    }
    return processDefinitionDtoList;
  }

  @Override
  public ProcessDefinitionDto getProcessDefinitionById(Long id) {
    List<ProcessInstance> processInstanceList = processInstanceRepository.findByProcessDefinition(
        id);

    ProcessDefinitionDto processDefinitionDto = processDefinitionMapper.
        processDefinitionToProcessDefinitionDto(
            processDefinitionRepository.findById(id).orElse(null));
    if (processInstanceList.isEmpty()) {
      processDefinitionDto.setHasInstance(false);
    } else {
      processDefinitionDto.setHasInstance(true);
    }
    return processDefinitionDto;

  }
}
