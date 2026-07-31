package com.africinvest.erp.service.impl.Deal;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.DealSnapshotMapper;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.CustomWorkflow;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.dto.workflow.StatusDto;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Deal.IDealSpecificationProviderService;
import com.africinvest.erp.service.Deal.IDealWorkflowKanbanService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealWorkflowKanbanServiceImpl implements IDealWorkflowKanbanService {


  private final DealRepository dealRepository;

  private final IWorkflowService workflowService;

  private final IDealService dealService;

  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final WorkflowDefinitionRepository workflowDefinitionRepository;

  private final DealSnapshotMapper dealSnapshotMapper;

  private final SessionBean sessionBean;

  private final StatusRepository statusRepository;

  private final IDealSpecificationProviderService dealServiceProvider;

  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  @Override
  @Transactional
  public DealKanban getInitDealKanban(int page, int itemPerPage, boolean relatedWorkflowVersion)
      throws WorkflowDefinitionNotFoundException {

    WorkflowDefinition retrievedWorkflowDefinition;

    CustomWorkflow customWorkflow = sessionBean.getUser().getCustomWorkflow();
    if (customWorkflow != null) {
      retrievedWorkflowDefinition = customWorkflow.getLatestWorkflowDefinition();
    } else {
      retrievedWorkflowDefinition = workflowService.getLastUsedWorkflowDefinition();
    }
    List<Status> pipelineStatusList = workflowService
        .getPipelineStatusFromWorkflowId(retrievedWorkflowDefinition.getId());

    LinkedHashMap<String, List<DealSnapshotDto>> dashboard = extractKanbanData(
        page,
        itemPerPage,
        retrievedWorkflowDefinition.getId(),
        pipelineStatusList,
        true,
        relatedWorkflowVersion
    );

    List<WorkflowDefinition> allUsedWorkflowDefinition = getAllUsedWorkflowDefinition(retrievedWorkflowDefinition);

    return new DealKanban(
        dashboard,
        retrievedWorkflowDefinition.getId(),
        workflowDefinitionMapper.customWorkflowToCustomWorkflowDto(
            retrievedWorkflowDefinition.getCustomWorkflow()),
        false,
        workflowDefinitionMapper.workflowDefinitionListToWorkflowDefinitionShortDtoList(
            allUsedWorkflowDefinition)
    );
  }

  @Override
  @Transactional
  public DealKanban getDealKanban(int page, int itemPerPage, Long workflowDefinitionId,
      Long customWorkflowId,
      boolean isCombineMode, boolean isSynonymMode) throws WorkflowDefinitionNotFoundException {
    WorkflowDefinition retrievedWorkflowDefinition = extractWorkflowDefinition(
        workflowDefinitionId,
        customWorkflowId);
    List<Status> pipelineStatusList = workflowService
        .getPipelineStatusFromWorkflowId(retrievedWorkflowDefinition.getId());
    LinkedHashMap<String, List<DealSnapshotDto>> dashboard = extractKanbanData(page,
        itemPerPage,
        retrievedWorkflowDefinition.getId(), pipelineStatusList, isCombineMode, isSynonymMode);
    List<WorkflowDefinition> allUsedWorkflowDefinition = getAllUsedWorkflowDefinition(retrievedWorkflowDefinition);
    return new DealKanban(dashboard, retrievedWorkflowDefinition.getId(),
        workflowDefinitionMapper.customWorkflowToCustomWorkflowDto(
            retrievedWorkflowDefinition.getCustomWorkflow()), false,
        workflowDefinitionMapper.workflowDefinitionListToWorkflowDefinitionShortDtoList(
            allUsedWorkflowDefinition));
  }

  private List<WorkflowDefinition> getAllUsedWorkflowDefinition(WorkflowDefinition retrievedWorkflowDefinition) {
    List<WorkflowDefinition> allUsedWorkflowDefinition =
        workflowDefinitionRepository.findByCustomWorkflowIdAndObsoleteIsFalse(
            retrievedWorkflowDefinition
                .getCustomWorkflow()
                .getId()
        );
    return allUsedWorkflowDefinition.stream()
        .filter(wf -> workflowDefinitionRepository.isWorkflowDefinitionUsed(wf.getId()) > 0).toList();
  }

  @Override
  @Transactional
  public List<DealSnapshotDto> getDealKanbanSection(int page, int itemPerPage, String statusLabel,
      Long workflowDefinitionId) {
    List<Deal> deals = dealRepository.findDealsByStatusAndWorkflowDefinition(
        PageRequest.of(page - 1, itemPerPage),
        statusLabel, workflowDefinitionId, sessionBean.getUser()).getContent();
    return dealSnapshotMapper.dealListToDealSnapshotDtoList(deals);
  }

  @Override
  public DealKanban getFiltredDealKanban(
      DealFilterAndSelectedWorkflowDefinitionDto filterAndWorkflow, int page, int itemsPerPage) {
    DealWorkflowFilterDto filter = filterAndWorkflow.getFilter();
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(
        filterAndWorkflow.getCustomWorkflowId());
    Long workflowDefinitionId = workflowDefinition.getId();
    LinkedHashMap<String, List<DealSnapshotDto>> pipelineStatusLabelToDealsMap = new LinkedHashMap<>();
    List<Status> pipelineStatusList = workflowService.getPipelineStatusFromWorkflowId(
        workflowDefinitionId);
    for (Status aPipelineStatus : pipelineStatusList) {
      if (!aPipelineStatus.getLabel().equalsIgnoreCase("Dead")) {
        pipelineStatusLabelToDealsMap.put(aPipelineStatus.getLabel(),
            new ArrayList<>());
      }
    }
    fillFilteredStatusToDealMap(page, itemsPerPage, filter, workflowDefinitionId,
        pipelineStatusLabelToDealsMap);
    DealKanban dealKanban = new DealKanban();
    dealKanban.setKanbanData(pipelineStatusLabelToDealsMap);
    dealKanban.setWorkflowDefinitionId(workflowDefinitionId);
    return dealKanban;
  }

  @Override
  public List<DealSnapshotDto> getFiltredDealKanbanSection(Long workFlowDefinitionId,
      DealFilterAndSelectedWorkflowDefinitionDto filterAndWorkflow, int page, int itemPerPage,
      String statusLabel) {
    DealWorkflowFilterDto filter = filterAndWorkflow.getFilter();
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(
        workFlowDefinitionId);
    Long workflowDefinitionId = workflowDefinition.getId();
    StatusDto statusDto = extractStatusDtoByWorkflowDefinitionAndLabel(workflowDefinitionId,
        statusLabel);
    List<Deal> deals = (List<Deal>) dealRepository.findFilteredDealsByStatusAndWorkflowCluster(
        workflowDefinitionId,
        statusDto, filter.getSector(), filter.getFunds(), filter.getOfficeInCharge(),
        filter.getLocations(),
        filter.getDealTemperature(), filter.getCombineDealsMode(), filter.getSynonymsMode(),
        PageRequest.of(page - 1, itemPerPage), true).getResults();
    return dealSnapshotMapper.dealListToDealSnapshotDtoList(deals);

  }

  private LinkedHashMap<String, List<DealSnapshotDto>> extractKanbanData(int page,
      int itemPerPage,
      Long workflowDefinitionId, List<Status> pipelineStatusList, boolean sameStatusName,
      boolean relatedWorkflowVersion) {
    LinkedHashMap<String, List<DealSnapshotDto>> result = new LinkedHashMap<>();
    for (Status aPipelineStatus : pipelineStatusList) {
      if (!aPipelineStatus.getLabel().equalsIgnoreCase("Dead")) {
        result.put(aPipelineStatus.getLabel(), new ArrayList<>());
      }
    }
    Map<String, StatusDto> statusLabelToStatusDto = new HashMap<>();
    for (Status aPipelineStatus : pipelineStatusList) {
      if (!aPipelineStatus.getLabel().equalsIgnoreCase("Dead")) {
        statusLabelToStatusDto.put(aPipelineStatus.getLabel(),
            workflowDefinitionMapper.statusToStatusDto(aPipelineStatus));
      }
    }
    fillStatusToDealMap(page, itemPerPage, workflowDefinitionId, result, sameStatusName,
        relatedWorkflowVersion,
        statusLabelToStatusDto);
    return result;
  }

  private WorkflowDefinition extractWorkflowDefinition(Long workflowDefinitionId,
      Long customWorkflowId)
      throws WorkflowDefinitionNotFoundException {
    WorkflowDefinition result;
    if (workflowDefinitionId != null) {
      result = workflowDefinitionRepository.findById(workflowDefinitionId).orElse(null);
      if (result == null) {
        throw new WorkflowDefinitionNotFoundException();
      }
    } else {
      List<WorkflowDefinition> workflowDefinitionList;
      if (customWorkflowId != null) {
        workflowDefinitionList = workflowDefinitionRepository
            .findLastUsedWorkflowDefinitionByCustomWorkflow(customWorkflowId,
                PageRequest.of(0, 1));
      } else {
        workflowDefinitionList = workflowDefinitionRepository
            .findLastUsedWorkflowDefinition(PageRequest.of(0, 1));
      }
      if (workflowDefinitionList.isEmpty()) {
        throw new WorkflowDefinitionNotFoundException();
      }
      result = workflowDefinitionList.get(0);
    }
    return result;
  }

  @Transactional
  public void fillFilteredStatusToDealMap(int page, int itemsPerPage,
      DealWorkflowFilterDto filter,
      Long workflowDefinitionId,
      LinkedHashMap<String, List<DealSnapshotDto>> pipelineStatusLabelToDealsMap) {
    for (String statusLabel : pipelineStatusLabelToDealsMap.keySet()) {
      StatusDto statusDto = extractStatusDtoByWorkflowDefinitionAndLabel(workflowDefinitionId,
          statusLabel);
      List<Deal> deals = (List<Deal>) dealRepository.findFilteredDealsByStatusAndWorkflowCluster(
              workflowDefinitionId, statusDto, filter.getSector(), filter.getFunds(),
              filter.getOfficeInCharge(),
              filter.getLocations(), filter.getDealTemperature(), filter.getCombineDealsMode(),
              filter.getSynonymsMode(), PageRequest.of(page - 1, itemsPerPage), true)
          .getResults();
      List<DealSnapshotDto> mapDealList = pipelineStatusLabelToDealsMap.get(statusLabel);
      mapDealList.addAll(dealSnapshotMapper.dealListToDealSnapshotDtoList(deals));
    }
  }

  @Transactional
  public void fillStatusToDealMap(int pageNumber, int itemPerPage, Long workflowDefinitionId,
      LinkedHashMap<String, List<DealSnapshotDto>> statusToDealsMap, boolean sameStatusName,
      boolean RelatedWorkflowVersion, Map<String, StatusDto> labelToStatus) {
    for (String statusLabel : statusToDealsMap.keySet()) {
      List<Deal> deals;
      if (sameStatusName) {
        Set<String> statusAndSynonymsLabel = new HashSet<>();
        if (RelatedWorkflowVersion) {
          extractOriginalStatus(labelToStatus.get(statusLabel), statusAndSynonymsLabel);
          Set<Long> ids = new HashSet<>();
          ids.add(labelToStatus.get(statusLabel).getId());
          extractSynonyms(ids);
          for (Long id : ids) {
            statusAndSynonymsLabel.add(
                statusRepository.findById(id).orElse(null).getLabel());
          }

        } else {
          statusAndSynonymsLabel.add(statusLabel);
        }
        DealFilterDto filter = new DealFilterDto();
        filter.setStatus(new ArrayList<>(statusAndSynonymsLabel));
        SpecificationConfig specificationConfig = new SpecificationConfig();
        Specification<Deal> specification =
            Specification.where(
                new EntitySpecification<>(
                    dealServiceProvider.getDealSpecification(
                        filter, "all", "false", specificationConfig),
                    specificationConfig));
        AccessRightsDealSpecification accessRightsDealSpecification = accessRightsSpecificationService.getDealSpecification(
            PrivilegeLevelsConstants.LIST_ACCESS);
        specification = specification.and(accessRightsDealSpecification);
        deals = dealRepository.findAll(specification,
                PageRequest.of(pageNumber - 1, itemPerPage))
            .getContent();
      } else {
        StatusDto statusDto = extractStatusDtoByWorkflowDefinitionAndLabel(
            workflowDefinitionId,
            statusLabel);
        deals = (List<Deal>) dealRepository.findFilteredDealsByStatusAndWorkflowCluster(
                workflowDefinitionId,
                statusDto, Collections.emptyList(), Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(), Collections.emptyList(),
                (byte) (sameStatusName ? 1 : 0),
                (byte) (RelatedWorkflowVersion ? 1 : 0),
                PageRequest.of(pageNumber - 1, itemPerPage),
                true)
            .getResults();
      }
      List<DealSnapshotDto> mapDealList = statusToDealsMap.get(statusLabel);
      mapDealList.addAll(dealSnapshotMapper.dealListToDealSnapshotDtoList(deals));
    }
  }

  private StatusDto extractStatusDtoByWorkflowDefinitionAndLabel(Long workflowDefinitionId,
      String statusLabel) {
    StatusDto result = null;
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(
        workflowDefinitionId).orElse(null);
    for (Status status : workflowDefinition.getStatusGroup().getStatus()) {
      if (status.getLabel().equalsIgnoreCase(statusLabel)) {
        result = workflowDefinitionMapper.statusToStatusDto(status);
      }
    }
    return result;
  }

  private void extractOriginalStatus(StatusDto status, Set<String> synonymsList) {
    synonymsList.add(status.getLabel());
    if (status.getOriginalStatus() != null) {
      extractOriginalStatus(status.getOriginalStatus(), synonymsList);
    }
  }

  private void extractSynonyms(Set<Long> ids) {
    int previous_size = ids.size();
    List<Status> statusList = statusRepository.extractSynonyms(ids);
    for (Status aStatus : statusList) {
      ids.add(aStatus.getId());
    }
    if (previous_size < ids.size()) {
      extractSynonyms(ids);
    }
  }
}
