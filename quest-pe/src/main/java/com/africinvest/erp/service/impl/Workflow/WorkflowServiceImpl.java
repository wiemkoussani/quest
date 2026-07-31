package com.africinvest.erp.service.impl.Workflow;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicLifeCycle;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.enumerations.WorkflowModificationEnum;
import com.africinvest.erp.exception.CustomWorkflowNotFoundException;
import com.africinvest.erp.exception.DeplicateStatusLabelException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsStatusConfigurationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceService;
import com.africinvest.erp.service.Workflow.IStatusWorkflowService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.utils.constants.TimeConstants;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkflowServiceImpl implements IWorkflowService {

  private final CustomWorkflowRepository customWorkflowRepository;

  private final WorkflowDefinitionRepository workflowDefinitionRepository;

  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final TransitionItemRepository transitionItemRepository;

  private final TransitionSnapshotRepository transitionSnapshotRepository;

  private final WorkflowRuleRepository workflowRuleRepository;

  private final CompanyRepository companyRepository;

  private final OverviewFieldsRepository overviewFieldsRepository;

  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository;

  private final IMetricTemplateInstanceService metricTemplateInstanceService;

  private final StatusRepository statusRepository;

  private final StatusGroupRepository statusGroupRepository;

  private final IStatusWorkflowService statusWorkflowService;

  private final DealRepository dealRepository;

  private final SessionBean sessionBean;

  private final AIUserRepository aiUserRepository;

  public static final int IN_PORTFOLIO_RANK = 1;

  public static final int EXITED_RANK = 2;

  public static final int DEAD_RANK = 3;

  private static boolean isInPortfolioOrExitedDeal(String type, Status status) {
    return (type.equals("inPortfolio") && status.getRelatedConcreteStatus() != null
        && status.getRelatedConcreteStatus().equals(DealStatusEnum.IN_PORTFOLIO))
        || (type.equals("exited") && status.getRelatedConcreteStatus() != null
        && status.getRelatedConcreteStatus().equals(DealStatusEnum.EXITED));
  }

  @Override
  @Transactional
  public CustomWorkflowDto saveCustomWorkflow(CustomWorkflowDto customWorkflowDtoReq)
      throws DeplicateStatusLabelException {
    CustomWorkflow customWorkflow = workflowDefinitionMapper.customWorkflowDtoToCustomWorkflow(
        customWorkflowDtoReq);
    CustomWorkflow savedCustomWorkflow = this.customWorkflowRepository.save(customWorkflow);
    WorkflowDefinition workflowDefinition = new WorkflowDefinition();
    workflowDefinition.setCustomWorkflow(customWorkflow);
    workflowDefinition.setWorkflowModification(WorkflowModificationEnum.CREATE_NEW_WORKFLOW);
    Date date = new Date();
    date.setTime(date.getTime() - TimeConstants.SECOND);
    workflowDefinition.setWorkflowModificationDate(date);
    workflowDefinition.setVersion(customWorkflow.getName());
    StatusGroup statusGroup = saveStatusGroup();
    generateOverViewFieldsVisibility(statusGroup);
    workflowDefinition.setStatusGroup(statusGroup);

    TransitionSnapshot transitionSnapshot = new TransitionSnapshot();
    transitionSnapshot.setCreationDate(new Date());
    transitionSnapshot.setStatusGroup(statusGroup);
    transitionSnapshot.setTransitionItemList(new ArrayList<>());
    transitionSnapshotRepository.save(transitionSnapshot);
    workflowDefinition.setTransitionSnapshot(transitionSnapshot);

    workflowDefinitionRepository.save(workflowDefinition);
    StatusDefintionDto statusDefintionDto = new StatusDefintionDto();
    statusDefintionDto.setCashflowStatusList(new ArrayList<>());
    statusDefintionDto.setStatusList(
        workflowDefinitionMapper.statusListToStatusDtoList(statusGroup.getStatus()));

    statusWorkflowService.saveStatus(savedCustomWorkflow.getId(), statusDefintionDto);
    return workflowDefinitionMapper.customWorkflowToCustomWorkflowDto(customWorkflow);
  }

  private void generateOverViewFieldsVisibility(StatusGroup statusGroup) {
    List<OverviewFields> savedOverviewFields = overviewFieldsRepository.findAll();
    List<OverviewFieldsStatusConfiguration> overviewFieldsStatusConfigurationList = new ArrayList<>();
    savedOverviewFields.forEach(field ->
        statusGroup.getStatus().forEach(status -> {
          OverviewFieldsStatusConfiguration overviewFieldsStatusConfiguration = new OverviewFieldsStatusConfiguration();
          overviewFieldsStatusConfiguration.setDisplayed(true);
          overviewFieldsStatusConfiguration.setAssociatedField(field);
          overviewFieldsStatusConfiguration.setStatus(status);
          overviewFieldsStatusConfiguration.setMandatory(false);
          overviewFieldsStatusConfigurationList.add(overviewFieldsStatusConfiguration);
        }));
    overviewFieldsStatusConfigurationRepository.saveAll(overviewFieldsStatusConfigurationList);
  }

  private StatusGroup saveStatusGroup() {
    StatusGroup statusGroup = new StatusGroup();
    statusGroup.setCreationDate(new Date());
    Status status1 = new Status();
    status1.setLabel("In Portfolio");
    status1.setRank(IN_PORTFOLIO_RANK);
    status1.setRelatedConcreteStatus(DealStatusEnum.IN_PORTFOLIO);
    status1.setDeletable(false);
    Status status3 = new Status();
    status3.setLabel("Exited");
    status3.setRank(EXITED_RANK);
    status3.setRelatedConcreteStatus(DealStatusEnum.EXITED);
    status1.setDeletable(false);
    Status status2 = new Status();
    status2.setLabel("Dead");
    status2.setRank(DEAD_RANK);
    status2.setRelatedConcreteStatus(DealStatusEnum.DEAD);
    status1.setDeletable(false);
    List<Status> statusList = List.of(status1, status2, status3);
    statusList = (List<Status>) statusRepository.saveAll(statusList);
    statusGroup.setStatus(statusList);
    statusGroup = statusGroupRepository.save(statusGroup);
    return statusGroup;
  }

  @Override
  @Transactional
  public void updateWorkflowDefinitionVersionName(Long workflowDefinitionId, String version) {
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(
        workflowDefinitionId).orElse(null);
    workflowDefinition.setVersion(version);
    workflowDefinitionRepository.save(workflowDefinition);
  }

  @Override
  public WorkflowDefinitionDto getLastDefinitionByCustomWorkflow(Long customWorkflowId) {
    WorkflowDefinitionDto response = null;
    WorkflowDefinition recentWorkflowDefinition = workflowDefinitionRepository
        .findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(customWorkflowId);
    if (recentWorkflowDefinition != null) {
      response = workflowDefinitionMapper.workflowDefinitionToWorkflowDefinitionDto(
          recentWorkflowDefinition);
    }
    return response;
  }

  @Override
  public ResultListWrapper<CustomWorkflowDto> getCustomWorkflowPage(int pageIndex,
      int itemPerPage) {
    Page<CustomWorkflow> customWorkflowPage = customWorkflowRepository
        .findAllByActiveTrue(PageRequest.of(pageIndex - 1, itemPerPage));
    List<CustomWorkflow> customWorkflowList = customWorkflowPage.getContent();
    Long totalCustomWorkflow = customWorkflowPage.getTotalElements();
    return new ResultListWrapper<>(totalCustomWorkflow,
        workflowDefinitionMapper.customWorkflowListToCustomWorkflowDtoList(customWorkflowList));
  }

  @Override
  public WorkflowVersionDto getLastWorkflowDefinitionIdByCustomWorkflow(Long customWorkflowId) {
    WorkflowVersionDto response = new WorkflowVersionDto();
    WorkflowDefinition recentWorkflowDefinition = workflowDefinitionRepository
        .findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(customWorkflowId);
    if (recentWorkflowDefinition != null) {
      response.setVersionId(recentWorkflowDefinition.getId());
    }
    return response;
  }

  @Override
  public List<CustomWorkflowDto> getAllCustomWorkflow() {
    List<CustomWorkflow> customWorkflowList = customWorkflowRepository.findAllByActiveTrue();
    return workflowDefinitionMapper.customWorkflowListToCustomWorkflowDtoList(customWorkflowList);
  }

  //to fix missed follow-on config
  @Override
  public void checkMissedFollowOnConfigForUsedWorkflowDefinition() {
    List<Deal> deals = dealRepository.findAllDeals();
    Set<Long> workflowDefinitionIds = new HashSet<>();
    deals.forEach(deal -> {
      if (deal.getDynamicLifeCycle() != null) {
        WorkflowDefinition workflowDefinition = deal.getDynamicLifeCycle().getWorkflowDefinition();
        if (workflowDefinition.getFollowOnEnableStatus().isEmpty()) {
          workflowDefinitionIds.add(workflowDefinition.getId());
        }
      }
    });
    workflowDefinitionIds.forEach(id -> {
      System.out.println("--------- workflowldefinition id:" + id);
      workflowDefinitionRepository.findById(id).get().getStatusGroup().getStatus().forEach(
          status -> System.out.println(
              "status(label,id)" + status.getLabel() + "/" + status.getId()));
    });
  }

  @Override
  public CustomWorkflowDto getLastUsedCustomWorkflow() throws CustomWorkflowNotFoundException {
    CustomWorkflow preferredWorkflow = sessionBean.getUser().getCustomWorkflow();
    if (preferredWorkflow != null) {
      return workflowDefinitionMapper.customWorkflowToCustomWorkflowDto(preferredWorkflow);
    }
    WorkflowDefinition lastUsedWorkflowDefinition = workflowDefinitionRepository
        .findFirst1ByOrderByWorkflowModificationDateDesc();
    if (lastUsedWorkflowDefinition == null) {
      throw new CustomWorkflowNotFoundException();
    }
    return workflowDefinitionMapper.customWorkflowToCustomWorkflowDto(
        lastUsedWorkflowDefinition.getCustomWorkflow());
  }

  @SuppressWarnings("Duplicates")
  @Override
  @Transactional
  public List<Status> getPipelineStatusFromWorkflowId(Long workflowDefinitionId) {
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(
        workflowDefinitionId).orElse(null);
    List<Status> pipelineStatuses = workflowDefinition.getStatusGroup().getStatus();
    pipelineStatuses = pipelineStatuses.stream()
        .filter(status -> status.getRelatedConcreteStatus() != null && status.getRelatedConcreteStatus().equals(DealStatusEnum.PIPELINE))
        .collect(
            Collectors.toList());
    Collections.sort(pipelineStatuses, (status1, status2) -> {
      if (status1.getRank().equals(status2.getRank())) {
        return 0;
      } else if (status1.getRank() < status2.getRank()) {
        return -1;
      } else {
        return 1;
      }
    });
    return pipelineStatuses;
  }

  @Override
  public List<Status> getAllPipelineStatus() {
    List<Status> allPipelineStatus = new ArrayList<>();
    List<WorkflowDefinition> allUsedWorkflowList = workflowDefinitionRepository.findAllUsedWorkflowDefinition();
    for (WorkflowDefinition workflowDefinition : allUsedWorkflowList) {
      for (Status status : workflowDefinition.getStatusGroup().getStatus()) {
        if (status.getRelatedConcreteStatus() == null || status.getRelatedConcreteStatus().equals(DealStatusEnum.PIPELINE)
            || status.getRelatedConcreteStatus()
            .equals(DealStatusEnum.DEAD)) {
          allPipelineStatus.add(status);
        }
      }
    }
    return allPipelineStatus;
  }

  @SuppressWarnings("Duplicates")
  @Override
  public List<Status> getAllPipelineStatusExcludeDeadStatus() {
    List<Status> allPipelineStatus = new ArrayList<>();
    List<WorkflowDefinition> allUsedWorkflowList = workflowDefinitionRepository.findAllUsedWorkflowDefinition();
    for (WorkflowDefinition workflowDefinition : allUsedWorkflowList) {
      for (Status status : workflowDefinition.getStatusGroup().getStatus()) {
        if (status.getRelatedConcreteStatus() == null || status.getRelatedConcreteStatus().equals(DealStatusEnum.PIPELINE)) {
          allPipelineStatus.add(status);
        }
      }
    }
    return allPipelineStatus;
  }

  @SuppressWarnings("Duplicates")
  @Override
  public List<Status> getAllPortfolioStatus() {
    List<Status> allPortfolioStatus = new ArrayList<>();
    List<WorkflowDefinition> allUsedWorkflowList = workflowDefinitionRepository.findAllUsedWorkflowDefinition();
    for (WorkflowDefinition workflowDefinition : allUsedWorkflowList) {

      List<Status> portfolioStatuses = workflowDefinition.getStatusGroup().getStatus();
      portfolioStatuses = portfolioStatuses.stream().filter(
              status -> status.getRelatedConcreteStatus() != null && status.getRelatedConcreteStatus().equals(DealStatusEnum.IN_PORTFOLIO))
          .collect(Collectors.toList());
      allPortfolioStatus.addAll(portfolioStatuses);

    }
    return allPortfolioStatus;
  }

  @Override
  public List<Status> getAllDeadStatus() {
    List<Status> allDeadStatus = new ArrayList<>();
    List<WorkflowDefinition> allUsedWorkflowList = workflowDefinitionRepository.findAllUsedWorkflowDefinition();
    for (WorkflowDefinition workflowDefinition : allUsedWorkflowList) {
      for (Status status : workflowDefinition.getStatusGroup().getStatus()) {
        if (status.getRelatedConcreteStatus() != null && status.getRelatedConcreteStatus()
            .equals(DealStatusEnum.DEAD)) {
          allDeadStatus.add(status);
        }
      }
    }
    return allDeadStatus;
  }

  @Override
  public boolean checkWorkflowNameExistence(String name) {
    return customWorkflowRepository.findByNameAndActiveTrue(name).size() > 0;
  }

  @Override
  @Transactional
  public WorkflowDefinition getLastUsedWorkflowDefinition()
      throws WorkflowDefinitionNotFoundException {
    List<WorkflowDefinition> workflowDefinitionList = workflowDefinitionRepository
        .findLastUsedWorkflowDefinition(PageRequest.of(0, 1));
    if (workflowDefinitionList.isEmpty()) {
      throw new WorkflowDefinitionNotFoundException();
    }
    return workflowDefinitionList.get(0);
  }

  @Override
  @Transactional
  public List<Status> getPortfolioStatusListByWorkflowDefinitionId(Long workflowDefinitionId) {
    WorkflowDefinition workflow = workflowDefinitionRepository.findById(workflowDefinitionId)
        .orElse(null);
    List<Status> portfolioStatuses = workflow.getStatusGroup().getStatus();
    portfolioStatuses = portfolioStatuses.stream().filter(
            status -> status.getRelatedConcreteStatus() != null && status.getRelatedConcreteStatus().equals(DealStatusEnum.IN_PORTFOLIO))
        .collect(
            Collectors.toList());

    return portfolioStatuses;
  }

  @SuppressWarnings("Duplicates")
  @Override
  public List<Status> getAllPortfolioAndExitedStatus() {
    List<Status> allPortfolioAndExitedStatus = new ArrayList<>();
    List<WorkflowDefinition> allUsedWorkflowList = workflowDefinitionRepository.findAllUsedWorkflowDefinition();
    for (WorkflowDefinition workflowDefinition : allUsedWorkflowList) {
      for (Status status : workflowDefinition.getStatusGroup().getStatus()) {
        if (status.getRelatedConcreteStatus() != null && (
            status.getRelatedConcreteStatus().equals(DealStatusEnum.EXITED)
                || status.getRelatedConcreteStatus().equals(DealStatusEnum.IN_PORTFOLIO))) {
          allPortfolioAndExitedStatus.add(status);
        }
      }
    }
    return allPortfolioAndExitedStatus;
  }

  @Override
  public List<Status> getAllExitedStatus() {
    List<Status> allExitedStatus = new ArrayList<>();
    List<WorkflowDefinition> allUsedWorkflowList = workflowDefinitionRepository.findAllUsedWorkflowDefinition();
    for (WorkflowDefinition workflowDefinition : allUsedWorkflowList) {
      for (Status status : workflowDefinition.getStatusGroup().getStatus()) {
        if (status.getRelatedConcreteStatus() != null && (
            status.getRelatedConcreteStatus().equals(DealStatusEnum.EXITED))) {
          allExitedStatus.add(status);
        }
      }
    }
    return allExitedStatus;
  }

  @Override
  public List<Status> getPortfolioOrExitedStatus(String type) {
    List<Status> allPortfolioOrExitedStatus = new ArrayList<>();
    List<WorkflowDefinition> allUsedWorkflowList = workflowDefinitionRepository.findAllUsedWorkflowDefinition();
    for (WorkflowDefinition workflowDefinition : allUsedWorkflowList) {
      for (Status status : workflowDefinition.getStatusGroup().getStatus()) {
        if (isInPortfolioOrExitedDeal(type, status)) {
          allPortfolioOrExitedStatus.add(status);
        }
      }
    }
    return allPortfolioOrExitedStatus;
  }

  @Override
  public List<WorkflowDefinitionDto> getAllUsedWorkflowDefinition() {
    List<WorkflowDefinitionDto> result = new ArrayList<>();
    List<WorkflowDefinition> allUsedWorkflowDefinition = workflowDefinitionRepository
        .findAllUsedWorkflowDefinition();
    for (WorkflowDefinition workflow : allUsedWorkflowDefinition) {
      result.add(workflowDefinitionMapper.workflowDefinitionToWorkflowDefinitionDto(workflow));
    }
    return result;
  }

  @Override
  public boolean hasCompleteDefinition(WorkflowDefinition workflowDefinition) {
    if (workflowDefinition.getStatusGroup() == null) {
      return false;
    }
    for (Status status : workflowDefinition.getStatusGroup().getStatus()) {
      if (status.getRelatedConcreteStatus() == null) {
        return false;
      }
    }
    if (workflowDefinition.getStatusGroup().getStatus().isEmpty()) {
      return false;
    }
    if (workflowDefinition.getTransitionSnapshot() == null) {
      return false;
    }
    if (workflowDefinition.getTransitionSnapshot().getTransitionItemList().isEmpty()) {
      return false;
    }
    if (workflowDefinition.getCoInvForkStatus() == null) {
      return false;
    }
    if (workflowDefinition.getCustomWorkflow().getTeamDefinition() == null) {
      return false;
    }
    if (workflowDefinition.getCustomWorkflow().getTeamDefinition().getTeamGroupList().isEmpty()) {
      return false;
    }
    for (TeamGroup teamGroup : workflowDefinition.getCustomWorkflow().getTeamDefinition()
        .getTeamGroupList()) {
      if (teamGroup.getTeamMemberList().isEmpty()) {
        return false;
      }
    }
    return !workflowDefinition.getCashflowStatusList().isEmpty();
  }

  @Override
  public List<StatusDto> getNeighborsStatus(DynamicLifeCycle dynamicLifeCycle) {
    List<StatusDto> result = new ArrayList<>();
    Status currentStatus = dynamicLifeCycle.getWorkflowInstance().getCurrentStatus();
    List<TransitionItem> permitTransitionList = transitionItemRepository.findBySourceAndTransitionSnapshot(
        currentStatus, dynamicLifeCycle.getWorkflowDefinition().getTransitionSnapshot());
    for (TransitionItem transitionItem : permitTransitionList) {
      result.add(workflowDefinitionMapper.statusToStatusDto(transitionItem.getDestination()));
    }
    return result;
  }

  @SuppressWarnings("Duplicates")
  @Override
  @Transactional
  public FollowOnConfiguration saveFollowOnConfiguration(Long customWorkflowId,
      FollowOnConfiguration followOnConfiguration) {

    WorkflowDefinition latestWorkflowDefinition = workflowDefinitionRepository
        .findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(customWorkflowId);

    CustomWorkflow followOnCustomWorkflow = null;
    if (followOnConfiguration.getFollowOnCustomWorkflow() != null) {
      followOnCustomWorkflow = workflowDefinitionMapper.customWorkflowDtoToCustomWorkflow(
          followOnConfiguration.getFollowOnCustomWorkflow());
    }
    latestWorkflowDefinition.setFollowOnEnableStatus(workflowDefinitionMapper.statusDtoListToStatusList(
        followOnConfiguration.getEnableFollowOnStatus()));
    latestWorkflowDefinition.setFollowOnApprovalStatus(workflowDefinitionMapper.statusDtoListToStatusList(
        followOnConfiguration.getApprovalFollowOnStatus()));
    latestWorkflowDefinition.setFollowOnCustomWorkflow(followOnCustomWorkflow);

    latestWorkflowDefinition.setWorkflowModificationDate(new Date());

    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.save(latestWorkflowDefinition);
    FollowOnConfiguration result = new FollowOnConfiguration();
    result.setEnableFollowOnStatus(
        workflowDefinitionMapper.statusListToStatusDtoList(
            workflowDefinition.getFollowOnEnableStatus()));
    result.setApprovalFollowOnStatus(
        workflowDefinitionMapper.statusListToStatusDtoList(
            workflowDefinition.getFollowOnApprovalStatus()));
    if (workflowDefinition.getFollowOnCustomWorkflow() != null) {
      result.setFollowOnCustomWorkflow(
          workflowDefinitionMapper.customWorkflowToCustomWorkflowDto(
              workflowDefinition.getFollowOnCustomWorkflow()));
    }
    return result;
  }

  @Override
  @Transactional
  public FollowOnConfiguration getFollowOnConfiguration(Long customWorkflowId) {
    FollowOnConfiguration result = new FollowOnConfiguration();
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository
        .findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(customWorkflowId);
    result.setEnableFollowOnStatus(
        workflowDefinitionMapper.statusListToStatusDtoList(
            workflowDefinition.getFollowOnEnableStatus()));
    result.setApprovalFollowOnStatus(
        workflowDefinitionMapper.statusListToStatusDtoList(
            workflowDefinition.getFollowOnApprovalStatus()));
    if (workflowDefinition.getFollowOnCustomWorkflow() != null) {
      result.setFollowOnCustomWorkflow(
          workflowDefinitionMapper.customWorkflowToCustomWorkflowDto(
              workflowDefinition.getFollowOnCustomWorkflow()));
    }
    return result;
  }

  @Override
  public FollowOnWorkflowParameters getFollowOnConfigurationParameters(Long customWorkflowId) {
    FollowOnWorkflowParameters result = new FollowOnWorkflowParameters();
    result.setAllCustomWorkflow(getAllCustomWorkflow());
    return result;
  }


  @Override
  public CustomWorkflowDto getCustomWorkflowByCompanyProfile(Long companyId) {
    Company company = companyRepository.findById(companyId).orElse(null);
    WorkflowDefinition lastSavedWorkflowDefinition = workflowDefinitionRepository
        .findFirst1ByOrderByWorkflowModificationDateDesc();
    CustomWorkflow result = lastSavedWorkflowDefinition.getCustomWorkflow(); // init in case company match no rule.
    List<WorkflowRule> workflowRuleList = workflowRuleRepository.findAllByOrderByRank();
    ResultListWrapper<CompanyProfile> allCompanyProfiles = this.metricTemplateInstanceService
        .findProfileByCompany(company);
    for (WorkflowRule workflowRule : workflowRuleList) {
      if (companyMatchsWorkflowRule(workflowRule, allCompanyProfiles.getResults())) {
        result = workflowRule.getWorkflow();
        break;
      }
    }
    return workflowDefinitionMapper.customWorkflowToCustomWorkflowDto(result);
  }


  private boolean companyMatchsWorkflowRule(WorkflowRule workflowRule,
      Collection<CompanyProfile> companyProfiles) {
    for (CompanyProfile profile : workflowRule.getCompanyProfiles()) {
      if (companyProfiles.contains(profile)) {
        return true;
      }
    }
    return false;
  }

  @Override
  @Transactional
  public void deleteWorkflowById(Long id) {
    aiUserRepository.dissociateWorkflow(id);
    customWorkflowRepository.setActiveFalse(id);
  }
}
