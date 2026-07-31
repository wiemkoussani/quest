package com.africinvest.erp.service.impl.Workflow;

import com.africinvest.erp.converters.mappers.ProcessDefinitionMapper;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.workflow.TransitionItem;
import com.africinvest.erp.domain.workflow.TransitionSnapshot;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.team.TeamMemberDto;
import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.WorkflowModificationEnum;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.deal.ICApprovalInstrumentTypeRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.workflow.TransitionItemRepository;
import com.africinvest.erp.repository.workflow.TransitionSnapshotRepository;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.erp.service.Workflow.ITransitionWorkflowService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransitionWorkflowServiceImpl implements ITransitionWorkflowService {

  private final TransitionSnapshotRepository transitionSnapshotRepository;

  private final TransitionItemRepository transitionItemRepository;

  private final WorkflowDefinitionRepository workflowDefinitionRepository;

  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final ProcessDefinitionMapper processDefinitionMapper;


  private final ICApprovalInstrumentTypeRepository icApprovalInstrumentTypeRepository;

  private final ParameterRepository parameterRepository;

  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository;


  @Override
  @Transactional
  public TransitionSnapshotDto saveTransitionSnapshot(Long customWorkflowId,
      List<TransitionItemDto> transitionItemListDto,
      WorkflowModificationEnum workflowModificationEnum) {

    List<TransitionItem> transitionItemList = workflowDefinitionMapper.transitionItemDtoListToTransitionItemList(
        transitionItemListDto);
    WorkflowDefinition latestWorkflowDefinition = workflowDefinitionRepository
        .findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(customWorkflowId);
    latestWorkflowDefinition.setAuditField(!latestWorkflowDefinition.isAuditField());
    TransitionSnapshot transitionSnapshot = latestWorkflowDefinition.getTransitionSnapshot();
    for (TransitionItem t : transitionItemList) {
      t.setTransitionSnapshot(transitionSnapshot);
    }
    Set<Long> ids = transitionItemList.stream().map(TransitionItem::getId).collect(Collectors.toSet());
    Set<TransitionItem> toBeRemovedTransitionItems = transitionSnapshot.getTransitionItemList().stream()
        .filter(transitionItem -> !ids.contains(transitionItem.getId()))
        .collect(Collectors.toSet());
    toBeRemovedTransitionItems.forEach(transitionItem -> transitionItem.setTransitionSnapshot(null));
    transitionItemRepository.saveAll(toBeRemovedTransitionItems);
    transitionItemRepository.saveAll(transitionItemList);
    transitionSnapshot.setTransitionItemList(transitionItemList);
    transitionSnapshotRepository.save(transitionSnapshot);
    latestWorkflowDefinition.setWorkflowModificationDate(new Date());
    workflowDefinitionRepository.save(latestWorkflowDefinition);

    return workflowDefinitionMapper.transitionSnapshotToTransitionSnapshotDto(
        latestWorkflowDefinition.getTransitionSnapshot());
  }

  @Override
  public TransitionSnapshotDto getLastTransitionSnapshotByCustomWorkflow(Long customWorkflowId)
      throws NullPointerException {
    WorkflowDefinition latestWorkflowDefinition = workflowDefinitionRepository
        .findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(customWorkflowId);
    TransitionSnapshot transitionSnapshot = latestWorkflowDefinition.getTransitionSnapshot();
    if (transitionSnapshot == null) {
      throw new NullPointerException();
    }
    return workflowDefinitionMapper.transitionSnapshotToTransitionSnapshotDto(transitionSnapshot);
  }

  @Override
  public ResultListWrapper<HistoryConfigItemDto> getHistoryConfigItemList(Long customWorkflowId,
      int page,
      int itemPerPage) {
    Page<WorkflowDefinition> workflowDefinitionPage = this.workflowDefinitionRepository
        .findAllByCustomWorkflowIdOrderByWorkflowModificationDateDesc(customWorkflowId,
            PageRequest.of(page - 1, itemPerPage));
    List<WorkflowDefinition> workflowDefinitionList = workflowDefinitionPage.getContent();
    Long total = workflowDefinitionPage.getTotalElements();
    List<HistoryConfigItemDto> historyConfigItemDtoList = new ArrayList<>();
    for (WorkflowDefinition workflowDefinition : workflowDefinitionList) {
      historyConfigItemDtoList.add(
          workflowDefinitionMapper.workflowDefinitionToHistoryConfigItemDto(workflowDefinition));
    }
    return new ResultListWrapper<>(total, historyConfigItemDtoList);
  }

  @Override
  public WorkflowDefinitionDto getLastWorkflowDefinition()
      throws WorkflowDefinitionNotFoundException {
    WorkflowDefinition lastWorkflowDefinition = this.workflowDefinitionRepository
        .findFirst1ByOrderByWorkflowModificationDateDesc();
    if (lastWorkflowDefinition == null) {
      throw new WorkflowDefinitionNotFoundException();
    } else {
      return workflowDefinitionMapper.workflowDefinitionToWorkflowDefinitionDto(
          lastWorkflowDefinition);
    }
  }

  @Override
  public WorkflowDefinitionDto getWorkflowDefinitionById(Long id)
      throws WorkflowDefinitionNotFoundException {
    WorkflowDefinition workflowDefinition = this.workflowDefinitionRepository.findById(id)
        .orElse(null);
    if (workflowDefinition == null) {
      throw new WorkflowDefinitionNotFoundException();
    } else {
      return workflowDefinitionMapper.workflowDefinitionToWorkflowDefinitionDto(workflowDefinition);
    }
  }

  @Override
  public WorkflowDefinitionDto getLastWorkflowDefinitionById(Long id)
      throws WorkflowDefinitionNotFoundException {
    WorkflowDefinition workflowDefinition = this.workflowDefinitionRepository.
        findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(id);
    if (workflowDefinition == null) {
      throw new WorkflowDefinitionNotFoundException();
    } else {
      return workflowDefinitionMapper.workflowDefinitionToWorkflowDefinitionDto(workflowDefinition);
    }
  }

  @Override
  @Transactional
  public TransitionSnapshotDto addTransitionItems(Long workflowDefinitionId,
      List<TransitionItemDto> transitionItemListDto) {
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(
        workflowDefinitionId).orElse(null);
    workflowDefinition.setAuditField(!workflowDefinition.isAuditField());
    TransitionSnapshot transitionSnapshot = workflowDefinition.getTransitionSnapshot();
    List<TransitionItem> transitionItemList = workflowDefinitionMapper.transitionItemDtoListToTransitionItemList(
        transitionItemListDto);
    for (TransitionItem transitionItem : transitionItemList) {
      transitionItem.setTransitionSnapshot(transitionSnapshot);
      transitionSnapshot.addTransitionItem(transitionItem);
    }
    transitionItemRepository.saveAll(transitionItemList);
    transitionSnapshotRepository.save(transitionSnapshot);
    return workflowDefinitionMapper.transitionSnapshotToTransitionSnapshotDto(transitionSnapshot);
  }

  @Override
  @Transactional
  public TransitionSnapshotDto updateTransitionValidators(Long workflowDefinitionId,
      List<TransitionValidatorsDto> transitionsValidatorsDto) {
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(
        workflowDefinitionId).orElse(null);
    workflowDefinition.setAuditField(!workflowDefinition.isAuditField());
    Map<Long, List<TeamMemberDto>> transitionIdToValidators = new HashMap<>();
    for (TransitionValidatorsDto transition : transitionsValidatorsDto) {
      transitionIdToValidators.put(transition.getId(), transition.getValidators());
    }
    List<TransitionItem> transitionItemList = workflowDefinition.getTransitionSnapshot()
        .getTransitionItemList();
    for (TransitionItem transitionItem : transitionItemList) {
      transitionItem.getValidators().clear();
      transitionItem.getValidators().addAll(
          workflowDefinitionMapper.teamMemberDtoListToTeamMemberList(
              transitionIdToValidators.get(transitionItem.getId())));
    }
    transitionItemRepository.saveAll(transitionItemList);
    return workflowDefinitionMapper.transitionSnapshotToTransitionSnapshotDto(
        workflowDefinition.getTransitionSnapshot());
  }

  @Override
  @Transactional
  public TransitionSnapshotDto updatePlannedProcess(Long workflowDefinitionId,
      List<TransitionPlannedProcessDto> transitionsPlannedProcessReq) {
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(
        workflowDefinitionId).orElse(null);
    workflowDefinition.setAuditField(!workflowDefinition.isAuditField());
    Map<Long, ProcessDefinitionDto> transitionIdToPlannedProcess = new HashMap<>();
    for (TransitionPlannedProcessDto transition : transitionsPlannedProcessReq) {
      transitionIdToPlannedProcess.put(transition.getId(), transition.getProcessDefinition());
    }
    List<TransitionItem> transitionItemList = workflowDefinition.getTransitionSnapshot()
        .getTransitionItemList();
    for (TransitionItem transitionItem : transitionItemList) {
      if (transitionIdToPlannedProcess.get(transitionItem.getId()) != null) {
        transitionItem.setProcessDefinition(
            processDefinitionMapper.processDefinitionDtoToProcessDefinition(
                transitionIdToPlannedProcess.get(transitionItem.getId())));
      } else {
        transitionItem.setProcessDefinition(null);
      }
    }
    transitionItemRepository.saveAll(transitionItemList);
    return workflowDefinitionMapper.transitionSnapshotToTransitionSnapshotDto(
        workflowDefinition.getTransitionSnapshot());
  }

  @Override
  public TransitionSnapshotDto getTransitionSnapshotByWorkflowDefinition(
      Long workflowDefinitionId, Integer revisionId) {
    WorkflowDefinition workflowDefinition = getWorkflowDefinitionFromRepository(
        workflowDefinitionId, revisionId);
    TransitionSnapshot transitionSnapshot = workflowDefinition.getTransitionSnapshot();
    if (transitionSnapshot == null) {
      throw new NullPointerException();
    }
    return workflowDefinitionMapper.transitionSnapshotToTransitionSnapshotDto(transitionSnapshot);
  }

  private WorkflowDefinition getWorkflowDefinitionFromRepository(Long workflowDefinitionId,
      Integer revisionId) {
    if (revisionId == null) {
      return workflowDefinitionRepository.findById(
          workflowDefinitionId).orElse(null);
    } else {
      return workflowDefinitionRepository.findRevision(workflowDefinitionId, revisionId).get()
          .getEntity();
    }
  }

  @Override
  @Transactional
  public TransitionSnapshotDto updateMandatoryFields(Long workflowDefinitionId,
      List<TransitionMandatoryFieldsDto> transitionMandatoryFieldsDtoList) {
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(
        workflowDefinitionId).orElse(null);
    workflowDefinition.setAuditField(!workflowDefinition.isAuditField());
    Map<Long, Set<MandatoryFieldsEnum>> transitionIdToMandatoryFields = new HashMap<>();
    for (TransitionMandatoryFieldsDto transition : transitionMandatoryFieldsDtoList) {
      transitionIdToMandatoryFields.put(transition.getId(), transition.getMandatoryFields());
      List<ICApprovalInstrumentType> dynamicICApprovalMandatoryFields = new ArrayList<>();
      List<Parameter> dynamicSubICApprovalMandatoryFields = new ArrayList<>();
      for (Long iCApprovalId : transition.getDynamicICApprovalMandatoryFields()) {
        dynamicICApprovalMandatoryFields.add(
            icApprovalInstrumentTypeRepository.findById(iCApprovalId).orElse(null));
      }
      for (Long subICApprovalId : transition.getDynamicSubICApprovalMandatoryFields()) {
        dynamicSubICApprovalMandatoryFields.add(
            parameterRepository.findById(subICApprovalId).orElse(null));
      }
      List<CompanyKeyDateParameter> companyKeyDateParameters = new ArrayList<>();
      if (transition.getDynamicCompanyKeyDatesMandatoryFields() != null) {
        companyKeyDateParameters.addAll((Collection) companyKeyDateParameterRepository.findAllById(
            transition.getDynamicCompanyKeyDatesMandatoryFields()));
      }
      List<Parameter> dynamicDealMainTerm = new ArrayList<>();
      if (transition.getDynamicDealMainTermMandatoryFields() != null) {
        dynamicDealMainTerm = (List<Parameter>) parameterRepository.findAllById(
            transition.getDynamicDealMainTermMandatoryFields());
      }

      TransitionItem transitionItem = transitionItemRepository.findById(transition.getId())
          .orElse(null);
      transitionItem.setDynamicICApprovalMandatoryFields(dynamicICApprovalMandatoryFields);
      transitionItem.setDynamicSubICApprovalMandatoryFields(dynamicSubICApprovalMandatoryFields);

      transitionItem.setCompanyKeyDateMandatoryFields(companyKeyDateParameters);
      transitionItem.setDealMainTermsMandatoryFields(dynamicDealMainTerm);
      transitionItemRepository.save(transitionItem);
    }
    List<TransitionItem> transitionItemList = workflowDefinition.getTransitionSnapshot()
        .getTransitionItemList();
    for (TransitionItem transitionItem : transitionItemList) {
      transitionItem.getMandatoryFields().clear();
      transitionItem.getMandatoryFields()
          .addAll(transitionIdToMandatoryFields.get(transitionItem.getId()));
    }
    transitionItemRepository.saveAll(transitionItemList);
    return workflowDefinitionMapper.transitionSnapshotToTransitionSnapshotDto(
        workflowDefinition.getTransitionSnapshot());
  }

  @Override
  @Transactional
  public void switchPlannedProcess(Long oldProcessId, ProcessDefinitionDto newProcess) {
    List<TransitionItem> transitionItemList = transitionItemRepository.findAllByProcessDefinition_Id(
        oldProcessId);
    for (TransitionItem transitionItem : transitionItemList) {
      transitionItem.setProcessDefinition(
          processDefinitionMapper.processDefinitionDtoToProcessDefinition(newProcess));
    }
  }

  @Override
  @Transactional
  public void detachPlannedProcess(Long oldProcessId) {
    List<TransitionItem> transitionItemList = transitionItemRepository.findAllByProcessDefinition_Id(
        oldProcessId);
    for (TransitionItem transitionItem : transitionItemList) {
      transitionItem.setProcessDefinition(null);
    }
  }
}
