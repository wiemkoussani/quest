package com.africinvest.erp.service.impl.Workflow;

import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.workflow.StatusDefintionDto;
import com.africinvest.erp.dto.workflow.StatusDto;
import com.africinvest.erp.dto.workflow.StatusGroupDto;
import com.africinvest.erp.exception.DeletedStatusHasActiveRequestException;
import com.africinvest.erp.exception.DeplicateStatusLabelException;
import com.africinvest.erp.exception.FoundDealAtDeletedStatusException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsStatusConfigurationRepository;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.Deal.IDynamicDealLifeCycleService;
import com.africinvest.erp.service.Workflow.IStatusWorkflowService;
import com.africinvest.erp.service.impl.dealAndCompany.CompanyStatusUpdateTask;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StatusWorkflowServiceImpl implements IStatusWorkflowService {

  private final StatusRepository statusRepository;
  private final StatusGroupRepository statusGroupRepository;

  private final TransitionSnapshotRepository transitionSnapshotRepository;

  private final TransitionItemRepository transitionItemRepository;

  private final WorkflowDefinitionRepository workflowDefinitionRepository;

  @Lazy
  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final DealRepository dealRepository;

  private final DynamicStatusModificationRequestRepository dynamicStatusModificationRequestRepository;

  private final DynamicValidationRequestRepository dynamicValidationRequestRepository;

  private final DynamicMoreInformationRequestRepository dynamicMoreInformationRequestRepository;
  private final OverviewFieldsRepository overviewFieldsRepository;

  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository;

  private final WorkflowInstanceRepository workflowInstanceRepository;

  private final IDynamicDealLifeCycleService dynamicDealLifeCycleService;

  private boolean hasDuplicateStatusLabel(List<StatusDto> statusDtoList) {
    Set<String> statusLabelSet = new HashSet<>();
    for (StatusDto statusDto : statusDtoList) {
      if (statusLabelSet.contains(statusDto.getLabel().toUpperCase())) {
        return true;
      }
      statusLabelSet.add(statusDto.getLabel().toUpperCase());
    }
    return false;
  }

  @Override
  @Transactional
  public StatusDto updateSplitStatus(Long workflowDefinitionId, StatusDto splitStatusReq) {
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(
        workflowDefinitionId).orElse(null);
    Status splitStatus = statusRepository.findById(splitStatusReq.getId()).orElse(null);
    workflowDefinition.setCoInvForkStatus(splitStatus);
    workflowDefinitionRepository.save(workflowDefinition);
    return workflowDefinitionMapper.statusToStatusDto(splitStatus);
  }

  @Override
  @Transactional
  public StatusDefintionDto updateStatus(Long workflowDefinitionId,
      StatusDefintionDto dealStatusDefinitionReq,
      boolean permitDeleteActiveRequest)
      throws DeplicateStatusLabelException, FoundDealAtDeletedStatusException,
      DeletedStatusHasActiveRequestException {
    if (hasDuplicateStatusLabel(dealStatusDefinitionReq.getStatusList())) {
      throw new DeplicateStatusLabelException();
    }
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(
        workflowDefinitionId).orElse(null);
    List<Status> statusListReq = workflowDefinitionMapper.statusDtoListToStatusList(
        dealStatusDefinitionReq.getStatusList());
    List<Status> deletedStatus = extractDeletedStatus(statusListReq,
        workflowDefinition.getStatusGroup().getStatus());
    if (existDealCurrentStatusEqualDeletedStatus(deletedStatus, workflowDefinition)) {
      throw new FoundDealAtDeletedStatusException();
    }
    List<DynamicStatusModificationRequest> activeRequest = findActiveRequestByDeletedStatus(
        deletedStatus,
        workflowDefinition);
    if (!activeRequest.isEmpty() && !permitDeleteActiveRequest) {
      throw new DeletedStatusHasActiveRequestException();
    }
    List<TransitionItem> transitionsToBeDeleted = extractUselessTransition(deletedStatus,
        workflowDefinition);
    transitionItemRepository.deleteAll(transitionsToBeDeleted);
    deleteRequests(deletedStatus, workflowDefinition);
    Map<Status, Status> retrievedStatusToMutatedStatus = handleUpdatedStatus(statusListReq,
        workflowDefinition.getStatusGroup().getStatus());
    this.statusRepository.saveAll(statusListReq);
    workflowDefinition.setStatusGroup(new StatusGroup());
    workflowDefinition.getStatusGroup().getStatus().addAll(statusListReq);
    statusGroupRepository.save(workflowDefinition.getStatusGroup());
    workflowDefinition.getTransitionSnapshot().setStatusGroup(workflowDefinition.getStatusGroup());
    for (TransitionItem transitionItem : workflowDefinition.getTransitionSnapshot()
        .getTransitionItemList()) {
      if (retrievedStatusToMutatedStatus.get(transitionItem.getSource()) != null) {
        transitionItem.setSource(retrievedStatusToMutatedStatus.get(transitionItem.getSource()));
      }
      if (retrievedStatusToMutatedStatus.get(transitionItem.getDestination()) != null) {
        transitionItem.setDestination(
            retrievedStatusToMutatedStatus.get(transitionItem.getDestination()));
      }
    }
    transitionItemRepository.saveAll(
        workflowDefinition.getTransitionSnapshot().getTransitionItemList());
    transitionSnapshotRepository.save(workflowDefinition.getTransitionSnapshot());
    if (deletedStatus.contains(workflowDefinition.getCoInvForkStatus())) {
      workflowDefinition.setCoInvForkStatus(null);
    }
    workflowDefinitionRepository.save(workflowDefinition);
    List<StatusDto> statusDtoList = workflowDefinitionMapper.statusListToStatusDtoList(
        workflowDefinition.getStatusGroup().getStatus());
    StatusDto splitStatus = (workflowDefinition.getCoInvForkStatus() != null)
        ? workflowDefinitionMapper.statusToStatusDto(workflowDefinition.getCoInvForkStatus())
        : null;
    List<StatusDto> cashflowStatusDtos = new ArrayList<>();
    if (workflowDefinition.getCashflowStatusList() != null) {
      for (Status status : workflowDefinition.getCashflowStatusList()) {
        cashflowStatusDtos.add(workflowDefinitionMapper.statusToStatusDto(status));
      }
    }
    handleDealsCurrentStatus(retrievedStatusToMutatedStatus, workflowDefinition);
    return new StatusDefintionDto(splitStatus, statusDtoList, cashflowStatusDtos);
  }

  private void handleDealsCurrentStatus(Map<Status, Status> retrievedStatusToMutatedStatus,
      WorkflowDefinition workflowDefinition) {
    for (Map.Entry<Status, Status> entry : retrievedStatusToMutatedStatus.entrySet()) {
      dealRepository.updateCurrentStatus(entry.getKey().getId(), entry.getValue().getId(),
          workflowDefinition.getId());
    }
  }

  private Map<Status, Status> handleUpdatedStatus(List<Status> statusListReq,
      List<Status> statusListRetrieved) {
    Map<Status, Status> result = new HashMap<>();
    for (Status statusReq : statusListReq) {
      for (Status statusRetrieved : statusListRetrieved) {
        if (statusReq.equals(statusRetrieved) && (
            (!statusReq.getRank().equals(statusRetrieved.getRank()))
                || (!statusReq.getLabel().equals(statusRetrieved.getLabel())))) {
          statusReq.setOriginalStatus(statusRetrieved);
          statusReq.setId(null);
          result.put(statusRetrieved, statusReq);
        }
      }
    }
    return result;
  }

  private void deleteRequests(List<Status> deletedStatus, WorkflowDefinition workflowDefinition) {
    List<TransitionItem> transitionsToBeDeleted = extractUselessTransition(deletedStatus,
        workflowDefinition);
    List<DynamicStatusModificationRequest> smrList = dynamicStatusModificationRequestRepository
        .findByDeal_DynamicLifeCycle_WorkflowDefinitionAndTransitionItemIn(workflowDefinition,
            transitionsToBeDeleted);
    dynamicMoreInformationRequestRepository
        .deleteByDynamicValidationRequest_DynamicStatusModificationRequestIn(smrList);
    dynamicValidationRequestRepository.deleteByDynamicStatusModificationRequestIn(smrList);
    dynamicStatusModificationRequestRepository.deleteAll(smrList);
  }

  private List<DynamicStatusModificationRequest> findActiveRequestByDeletedStatus(
      List<Status> deletedStatus,
      WorkflowDefinition workflowDefinition) {
    List<DynamicStatusModificationRequest> result = new ArrayList<>();
    List<TransitionItem> transitionsToBeDeleted = extractUselessTransition(deletedStatus,
        workflowDefinition);
    List<DynamicStatusModificationRequest> smrList = dynamicStatusModificationRequestRepository
        .findByValidatedIsNullAndDeal_DynamicLifeCycle_WorkflowDefinitionAndTransitionItemIn(
            workflowDefinition,
            transitionsToBeDeleted);
    if (smrList != null) {
      result.addAll(smrList);
    }
    return result;
  }

  public List<TransitionItem> extractUselessTransition(Collection<Status> deletedStatus,
      WorkflowDefinition workflowDefinition) {
    List<TransitionItem> transitionsToBeDeleted = new ArrayList<>();
    if (workflowDefinition.getTransitionSnapshot() == null) {
      return transitionsToBeDeleted;
    }
    for (TransitionItem transitionItem : workflowDefinition.getTransitionSnapshot()
        .getTransitionItemList()) {
      if (deletedStatus.contains(transitionItem.getSource())
          || deletedStatus.contains(transitionItem.getDestination())) {
        transitionsToBeDeleted.add(transitionItem);
      }
    }
    return transitionsToBeDeleted;
  }

  private boolean existDealCurrentStatusEqualDeletedStatus(List<Status> deletedStatus,
      WorkflowDefinition workflowDefinition) {
    return dealRepository
        .existsDealByDynamicLifeCycle_WorkflowDefinitionAndDynamicLifeCycle_WorkflowInstance_CurrentStatusIn(
            workflowDefinition, deletedStatus);
  }

  private List<Status> extractDeletedStatus(List<Status> statusListReq,
      List<Status> retrievedStatusList) {
    List<Status> result = new ArrayList<>();
    for (Status aRetrievedStatus : retrievedStatusList) {
      if (!statusListReq.contains(aRetrievedStatus)) {
        result.add(aRetrievedStatus);
      }
    }
    return result;
  }

  @SuppressWarnings("Duplicates")
  @Override
  @Transactional
  public StatusDefintionDto saveStatus(Long customWorkflowId, StatusDefintionDto statusDefintionDto)
      throws DeplicateStatusLabelException {
    List<StatusDto> statusListDto = statusDefintionDto.getStatusList();
    if (hasDuplicateStatusLabel(statusListDto)) {
      throw new DeplicateStatusLabelException();
    }

    List<Status> statusList = workflowDefinitionMapper.statusDtoListToStatusList(statusListDto);
    WorkflowDefinition latestWorkflowDefinition = workflowDefinitionRepository.findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(
        customWorkflowId);
    latestWorkflowDefinition.setAuditField(!latestWorkflowDefinition.isAuditField());
    StatusGroup statusGroup = latestWorkflowDefinition.getStatusGroup();
    this.statusRepository.saveAll(statusList);
    Set<Long> newStatusIds = statusList.stream().map(Status::getId).collect(Collectors.toSet());
    Set<Status> toBeRemovedStatusSet = statusGroup.getStatus().stream()
        .filter(status -> !newStatusIds.contains(status.getId()))
        .collect(Collectors.toSet());

    List<TransitionItem> transitionsToBeDeleted = extractUselessTransition(toBeRemovedStatusSet,
        latestWorkflowDefinition);
    transitionsToBeDeleted.forEach(transitionItem -> transitionItem.setTransitionSnapshot(null));
    transitionItemRepository.saveAll(transitionsToBeDeleted);

    List<Long> oldStatusIds = statusListDto.stream().filter(e -> e.getId() != null)
        .mapToLong(StatusDto::getId).boxed().collect(Collectors.toList());
    List<Status> newSavedStatus = statusList.stream().filter(e -> !oldStatusIds.contains(e.getId()))
        .collect(Collectors.toList());
    addVisibilityToNewStatus(newSavedStatus);
    statusGroup.setStatus(statusList);
    statusGroupRepository.save(statusGroup);
    latestWorkflowDefinition.getTransitionSnapshot().setStatusGroup(statusGroup);

    List<Status> savedStatusList = new ArrayList<>();
    this.statusRepository.saveAll(statusList).forEach(savedStatusList::add);
    List<Status> cashflowStatusList = new ArrayList<>();
    statusDefintionDto.getCashflowStatusList().forEach(cashflowStatus -> {
          Status savedStatus = savedStatusList.stream().filter(status -> status.getLabel().equals(cashflowStatus.getLabel())).findFirst().get();
          cashflowStatusList.add(savedStatus);
        }
    );

    if (statusDefintionDto.getCoInvForkStatus() != null) {
      Status coInvForkStatus = savedStatusList.stream()
          .filter(status -> status.getLabel().equals(statusDefintionDto.getCoInvForkStatus().getLabel())).findFirst().get();
      latestWorkflowDefinition.setCoInvForkStatus(coInvForkStatus);
    }

    latestWorkflowDefinition.setCashflowStatusList(cashflowStatusList);

    replaceDeletedStatuses(statusDefintionDto.getStatusReplacementMap(), savedStatusList, latestWorkflowDefinition);

    latestWorkflowDefinition.setWorkflowModificationDate(new Date());
    workflowDefinitionRepository.save(latestWorkflowDefinition);

    WorkflowDefinition workflowDefinition = latestWorkflowDefinition;
    StatusDto coInvForkStatusDto = null;
    if (workflowDefinition.getCoInvForkStatus() != null) {
      coInvForkStatusDto = workflowDefinitionMapper.statusToStatusDto(
          workflowDefinition.getCoInvForkStatus());
    }

    List<StatusDto> cashflowStatusDtos = new ArrayList<>();
    if (workflowDefinition.getCashflowStatusList() != null) {
      for (Status status : workflowDefinition.getCashflowStatusList()) {
        cashflowStatusDtos.add(workflowDefinitionMapper.statusToStatusDto(status));
      }
    }
    List<StatusDto> statusDtoList = workflowDefinitionMapper.statusListToStatusDtoList(
        workflowDefinition.getStatusGroup().getStatus());

    new Thread(new CompanyStatusUpdateTask(dynamicDealLifeCycleService)).start();
    return new StatusDefintionDto(coInvForkStatusDto, statusDtoList, cashflowStatusDtos);
  }


  public void replaceDeletedStatuses(Map<Long, String> replacementStatusMap, Collection<Status> statuses,
      WorkflowDefinition workflowDefinition) {
    if (replacementStatusMap == null) {
      return;
    }
    replacementStatusMap.forEach((id, statusLabel) -> {
      Status status = statuses.stream().filter(status1 -> status1.getLabel().equals(statusLabel)).findFirst().get();
      updateDynamicStatusModificationRequests(id, status);
      updateDynamicValidationRequests(id, status);
      updateTransitionItems(id, status);
      updateWorkflowInstances(id, status);
      updateWorkflowDefinitions(id, status, workflowDefinition);

    });
  }

  public void updateDynamicStatusModificationRequests(Long id, Status status) {
    List<DynamicStatusModificationRequest> dynamicStatusModificationRequests = dynamicStatusModificationRequestRepository.findAllByRequestedStatusId(
        id);
    dynamicStatusModificationRequests.forEach(
        dynamicStatusModificationRequest -> dynamicStatusModificationRequest.setRequestedStatus(status));
    dynamicStatusModificationRequestRepository.saveAll(dynamicStatusModificationRequests);
  }

  public void updateDynamicValidationRequests(Long id, Status status) {
    List<DynamicValidationRequest> dynamicValidationRequests = dynamicValidationRequestRepository.findAllByRequestedStatusId(
        id);
    dynamicValidationRequests.forEach(
        dynamicValidationRequest -> dynamicValidationRequest.setRequestedStatus(status));
    dynamicValidationRequestRepository.saveAll(dynamicValidationRequests);

  }

  public void updateTransitionItems(Long id, Status status) {
    List<TransitionItem> transitionItems = transitionItemRepository.findBySource_IdOrDestination_Id(id, id);
    transitionItems.forEach(transitionItem -> {
      if (transitionItem.getSource().getId().equals(id)) {
        transitionItem.setSource(status);
      } else {
        transitionItem.setDestination(status);
      }
    });
    transitionItemRepository.saveAll(transitionItems);

  }


  public void updateWorkflowInstances(Long id, Status status) {
    List<WorkflowInstance> workflowInstances = workflowInstanceRepository.findByCurrentStatus_Id(id);
    workflowInstances.forEach(
        workflowInstance -> workflowInstance.setCurrentStatus(status));
    workflowInstanceRepository.saveAll(workflowInstances);

  }

  public void updateWorkflowDefinitions(Long id, Status status, WorkflowDefinition workflowDefinition) {
    if (workflowDefinition.getFollowOnEnableStatus().removeIf(status1 -> status1.getId().equals(id))) {
      workflowDefinition.getFollowOnEnableStatus().add(status);
    }
    if (workflowDefinition.getFollowOnApprovalStatus().removeIf(status1 -> status1.getId().equals(id))) {
      workflowDefinition.getFollowOnApprovalStatus().add(status);
    }

    workflowDefinitionRepository.save(workflowDefinition);

  }


  private void addVisibilityToNewStatus(List<Status> newSavedStatus) {
    List<OverviewFields> savedOverviewFields = overviewFieldsRepository.findAll();
    List<OverviewFieldsStatusConfiguration> overviewFieldsStatusConfigurationList = new ArrayList<>();
    savedOverviewFields.forEach(field ->
        newSavedStatus.forEach(status -> {
          OverviewFieldsStatusConfiguration overviewFieldsStatusConfiguration = new OverviewFieldsStatusConfiguration();
          overviewFieldsStatusConfiguration.setDisplayed(true);
          overviewFieldsStatusConfiguration.setAssociatedField(field);
          overviewFieldsStatusConfiguration.setStatus(status);
          overviewFieldsStatusConfiguration.setMandatory(false);
          overviewFieldsStatusConfigurationList.add(overviewFieldsStatusConfiguration);
        }));
    overviewFieldsStatusConfigurationRepository.saveAll(overviewFieldsStatusConfigurationList);
  }


  @Override
  public StatusDefintionDto getLastStatusByCustomWorkflow(Long customWorkflowId) {
    StatusGroupDto statusGroupDto = new StatusGroupDto();
    StatusDto coInvForkStatusDto = null;
    List<StatusDto> cashflowStatusDto = new ArrayList<>();
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository
        .findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(customWorkflowId);
    if (workflowDefinition != null) {
      if (workflowDefinition.getStatusGroup() != null) {
        statusGroupDto = workflowDefinitionMapper.statusGroupToStatusGroupDto(
            workflowDefinition.getStatusGroup());
      }
      if (workflowDefinition.getCoInvForkStatus() != null) {
        coInvForkStatusDto = workflowDefinitionMapper.statusToStatusDto(
            workflowDefinition.getCoInvForkStatus());
      }
      if (workflowDefinition.getCashflowStatusList() != null) {
        for (Status status : workflowDefinition.getCashflowStatusList()) {
          cashflowStatusDto.add(workflowDefinitionMapper.statusToStatusDto(status));
        }
      }
    }
    return new StatusDefintionDto(coInvForkStatusDto, statusGroupDto.getStatus(),
        cashflowStatusDto);
  }

  @SuppressWarnings("Duplicates")
  @Override
  public StatusDefintionDto getLastStatusByWorkflowDefinition(Long workflowDefinitionId) {
    StatusGroupDto statusGroupDto = new StatusGroupDto();
    StatusDto coInvForkStatusDto = null;
    List<StatusDto> cashflowStatusDtos = new ArrayList<>();
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(
        workflowDefinitionId).orElse(null);
    if (workflowDefinition != null) {
      if (workflowDefinition.getStatusGroup() != null) {
        statusGroupDto = workflowDefinitionMapper.statusGroupToStatusGroupDto(
            workflowDefinition.getStatusGroup());
      }
      if (workflowDefinition.getCoInvForkStatus() != null) {
        coInvForkStatusDto = workflowDefinitionMapper.statusToStatusDto(
            workflowDefinition.getCoInvForkStatus());
      }

      if (workflowDefinition.getCashflowStatusList() != null) {
        for (Status status : workflowDefinition.getCashflowStatusList()) {
          cashflowStatusDtos.add(workflowDefinitionMapper.statusToStatusDto(status));
        }
      }
    }
    return new StatusDefintionDto(coInvForkStatusDto, statusGroupDto.getStatus(),
        cashflowStatusDtos);
  }
}
