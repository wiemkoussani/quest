package com.africinvest.erp.service.impl.Workflow;

import com.africinvest.erp.agentic.model.deal.TeamMemberModelDTO;
import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.relations.UserDynamicLink;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.CustomWorkflow;
import com.africinvest.erp.domain.workflow.DynamicValidationRequest;
import com.africinvest.erp.domain.workflow.ProcessArtifactDefinition;
import com.africinvest.erp.domain.workflow.ProcessDefinition;
import com.africinvest.erp.domain.workflow.ProcessStepDefinition;
import com.africinvest.erp.domain.workflow.TeamDefinition;
import com.africinvest.erp.domain.workflow.TeamGroup;
import com.africinvest.erp.domain.workflow.TeamMember;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.deal.DynamicDealTeamDto;
import com.africinvest.erp.dto.relations.UserLinkTypeScopeEnum;
import com.africinvest.erp.dto.team.TeamDefinitionDto;
import com.africinvest.erp.dto.team.TeamGroupDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.StepTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.enumerations.TeamDefinitionMembershipEnum;
import com.africinvest.erp.enumerations.TeamMemberType;
import com.africinvest.erp.exception.DealTeamNotFoundException;
import com.africinvest.erp.exception.ProcessEmptyAssigneesListException;
import com.africinvest.erp.repository.deal.DynamicDealTeamRepository;
import com.africinvest.erp.repository.parameter.OfficeRepository;
import com.africinvest.erp.repository.relations.UserDynamicLinkRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.CustomWorkflowRepository;
import com.africinvest.erp.repository.workflow.DynamicValidationRequestRepository;
import com.africinvest.erp.repository.workflow.ProcessDefinitionRepository;
import com.africinvest.erp.repository.workflow.TeamDefinitionRepository;
import com.africinvest.erp.repository.workflow.TeamGroupRepository;
import com.africinvest.erp.repository.workflow.TeamMemberInstanceRepository;
import com.africinvest.erp.repository.workflow.TeamMemberRepository;
import com.africinvest.erp.repository.workflow.TransitionItemRepository;
import com.africinvest.erp.repository.workflow.TransitionSnapshotRepository;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Workflow.ITeamWorkflowService;
import com.africinvest.erp.service.accessRights.ITeamMapService;
import com.africinvest.erp.service.process.IProcessBuilderService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TeamWorkflowServiceImpl implements ITeamWorkflowService {

  private final IProcessBuilderService processBuilderService;

  private final TeamDefinitionRepository teamDefinitionRepository;

  private final TeamGroupRepository teamGroupRepository;

  private final TeamMemberRepository teamMemberRepository;

  private final WorkflowDefinitionRepository workflowDefinitionRepository;

  private final TransitionSnapshotRepository transitionSnapshotRepository;

  private final TransitionItemRepository transitionItemRepository;

  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final DynamicDealTeamRepository dynamicDealTeamRepository;

  private final TeamMemberInstanceRepository teamMemberInstanceRepository;

  private final AIUserRepository aiUserRepository;

  private final DynamicValidationRequestRepository dynamicValidationRequestRepository;

  private final OfficeRepository officeRepository;

  private final IDealService dealService;

  private final AuditUtils auditUtils;

  private final AIUserMapper aiUserMapper;

  private final CustomWorkflowRepository customWorkflowRepository;

  private final ProcessDefinitionRepository processDefinitionRepository;

  private final ITeamMapService teamMapService;

  private final UserDynamicLinkRepository userDynamicLinkRepository;

  @Override
  @Transactional
  public List<TeamGroupDto> saveTeamDefinition(Long customWorkflowId, List<TeamGroupDto> teamGroupDtoList)
      throws ProcessEmptyAssigneesListException {
    Optional<CustomWorkflow> customWorkflow = Optional.empty();
    List<TeamGroup> teamGroups = workflowDefinitionMapper.teamGroupDtoListToTeamGroupList(teamGroupDtoList);
    Optional<TeamDefinition> teamDefinitionOpt = customWorkflowRepository.findById(customWorkflowId).map(CustomWorkflow::getTeamDefinition);

    TeamDefinition teamDefinition;
    if (teamDefinitionOpt.isEmpty()) {
      customWorkflow = customWorkflowRepository.findById(customWorkflowId);
      teamDefinition = new TeamDefinition();
      final Date creationDate = new Date();
      teamDefinition.setCreationDate(creationDate);
      teamDefinition.setRelatedTo(TeamDefinitionMembershipEnum.WORKFLOW);
    } else {
      teamDefinition = teamDefinitionOpt.get();
    }
    syncWithProcessDefinitionsByCustomWorkflowIdAndUpdateDynamicLinks(teamDefinition, teamGroups, customWorkflowId);
    this.saveTeamGroups(teamGroups);
    teamDefinition.setTeamGroupList(teamGroups);
    this.teamDefinitionRepository.save(teamDefinition);

    //Update workflow when team is added for the first time
    if (customWorkflow.isPresent() && customWorkflow.get().getTeamDefinition() == null) {
      customWorkflow.get().setTeamDefinition(teamDefinition);
      customWorkflow.ifPresent(customWorkflowRepository::save);
    }

    List<TeamGroup> response = teamDefinition.getTeamGroupList();
    updateUserDynamicLinkTeamMember();
    return workflowDefinitionMapper.teamGroupListToTeamGroupDtoList(response);
  }

  private void syncWithProcessDefinitionsByCustomWorkflowIdAndUpdateDynamicLinks(TeamDefinition teamDefinition, List<TeamGroup> teamGroups,
      Long customWorkflowId) throws ProcessEmptyAssigneesListException {

    // Get current team groups and members
    List<TeamGroup> oldTeamGroups = teamDefinition.getTeamGroupList();
    List<Long> oldTeamMembers = oldTeamGroups.stream().flatMap(group -> group.getTeamMemberList().stream()).map(TeamMember::getId)
        .collect(Collectors.toList());

    // Sync process definitions based on workflow ID
    syncWithProcessDefinitionsByCustomWorkflowId(customWorkflowId, teamGroups);

    // Find team groups and members that no longer exist
    Set<Long> unattachedTeamGroupIds = oldTeamGroups.stream().filter(oldGroup -> !teamGroups.contains(oldGroup)).map(TeamGroup::getId)
        .collect(Collectors.toSet());
    List<Long> newTeamMembers = teamGroups.stream().flatMap(teamGroup -> teamGroup.getTeamMemberList().stream())
        .collect(Collectors.toList()).stream().filter(t -> t.getId() != null).map(TeamMember::getId).collect(Collectors.toList());

    deleteDefaultTeamSetting();

    Set<Long> teamMembersToDelete = oldTeamMembers.stream().filter(t -> !newTeamMembers.contains(t)).collect(Collectors.toSet());

    // Delete unused dynamic links
    userDynamicLinkRepository.deleteByTeamGroupIdIn(unattachedTeamGroupIds);
    userDynamicLinkRepository.deleteByTeamMemberIdIn(teamMembersToDelete);
  }

  public void updateUserDynamicLinkTeamMember() {
    List<UserDynamicLink> userDynamicLinks = userDynamicLinkRepository.findAll();
    for (UserDynamicLink userDynamicLink : userDynamicLinks) {
      userDynamicLink.updateLinkSubType();
    }
    userDynamicLinkRepository.saveAll(userDynamicLinks);
  }

  private void syncWithProcessDefinitionsByCustomWorkflowId(Long customWorkflowId, List<TeamGroup> teamGroupList)
      throws ProcessEmptyAssigneesListException {

    List<ProcessDefinition> processDefinitionList = processDefinitionRepository.getActiveProcessDefinitionListByWorkflow_Id(
        customWorkflowId);

    for (ProcessDefinition processDefinition : processDefinitionList) {
      for (ProcessStepDefinition processStep : processDefinition.getSteps()) {

        if (processStep.getType().equals(StepTypeEnum.VALIDATION)) {
          syncProcessValidators(teamGroupList, processStep);
        } else if (processStep.getType().equals(StepTypeEnum.MANDATORY_FIELDS_fORM)) {
          syncMandatoryFieldsAssigneesAndValidators(teamGroupList, processStep);
        } else if (processStep.getType().equals(StepTypeEnum.CHECKLIST)) {
          syncChecklistAssigneesAndValidators(teamGroupList, processStep);
        } else if (processStep.getType().equals(StepTypeEnum.DOCUMENTS)) {
          syncArtifactsAssigneesAndValidators(teamGroupList, processStep);
        }

      }

    }
  }

  private void syncArtifactsAssigneesAndValidators(List<TeamGroup> teamGroupList, ProcessStepDefinition processStep)
      throws ProcessEmptyAssigneesListException {

    for (ProcessArtifactDefinition artifact : processStep.getProcessArtifactDefinitions()) {
      List<TeamMember> artifactValidators = syncProcessAssignee(artifact.getValidators(), teamGroupList);
      artifact.getValidators().clear();
      artifact.setValidators(artifactValidators);

      List<TeamMember> artifactUploaders = syncProcessAssignee(artifact.getUploaders(), teamGroupList);
      if (artifactUploaders.isEmpty()) {
        String errMsg = "This is an attempt to delete all team members that are assigned to " + "this step &lt;<b>" + processStep.getLabel()
            + "</b>&gt; " + "of the process <b>" + processStep.getProcessDefinition().getName() + "</b>";
        throw new ProcessEmptyAssigneesListException(errMsg);
      }
      artifact.getUploaders().clear();
      artifact.setUploaders(artifactUploaders);
    }
  }

  private void syncProcessValidators(List<TeamGroup> teamGroupList, ProcessStepDefinition processStep)
      throws ProcessEmptyAssigneesListException {

    List<TeamMember> processValidators = syncProcessAssignee(processStep.getValidators(), teamGroupList);
    if (processValidators.isEmpty()) {
      String errMsg =
          "This is an attempt to delete all team members that are assigned to " + "this step &lt;<b>" + processStep.getLabel() + "</b>&gt; "
              + "of the process <b>" + processStep.getProcessDefinition().getName() + "</b>";
      throw new ProcessEmptyAssigneesListException(errMsg);
    }
    processStep.getValidators().clear();
    processStep.setValidators(processValidators);
  }

  private void syncChecklistAssigneesAndValidators(List<TeamGroup> teamGroupList, ProcessStepDefinition processStep)
      throws ProcessEmptyAssigneesListException {

    //checklist validators
    List<TeamMember> checklistValidators = syncProcessAssignee(processStep.getProcessChecklistDefinition().getValidators(), teamGroupList);
    processStep.getProcessChecklistDefinition().getValidators().clear();
    processStep.getProcessChecklistDefinition().setValidators(checklistValidators);

    //checklist assignees
    List<TeamMember> checklistAssignees = syncProcessAssignee(processStep.getProcessChecklistDefinition().getAssignees(), teamGroupList);
    if (checklistAssignees.isEmpty()) {
      String errMsg =
          "This is an attempt to delete all team members that are assigned to " + "this step &lt;<b>" + processStep.getLabel() + "</b>&gt; "
              + "of the process <b>" + processStep.getProcessDefinition().getName() + "</b>";
      throw new ProcessEmptyAssigneesListException(errMsg);
    }
    processStep.getProcessChecklistDefinition().getAssignees().clear();
    processStep.getProcessChecklistDefinition().setAssignees(checklistAssignees);
  }

  private void syncMandatoryFieldsAssigneesAndValidators(List<TeamGroup> teamGroupList, ProcessStepDefinition processStep)
      throws ProcessEmptyAssigneesListException {

    //mandatory fields validators
    List<TeamMember> mandatoryFieldValidators = syncProcessAssignee(processStep.getProcessMandatoryFieldsDefinition().getValidators(),
        teamGroupList);
    processStep.getProcessMandatoryFieldsDefinition().getValidators().clear();
    processStep.getProcessMandatoryFieldsDefinition().setValidators(mandatoryFieldValidators);

    //mandatory fields assignees
    List<TeamMember> mandatoryFieldsAssignees = syncProcessAssignee(processStep.getProcessMandatoryFieldsDefinition().getAssignees(),
        teamGroupList);
    if (mandatoryFieldsAssignees.isEmpty()) {
      String errMsg =
          "This is an attempt to delete all team members that are assigned to " + "this step &lt;<b>" + processStep.getLabel() + "</b>&gt; "
              + "of the process <b>" + processStep.getProcessDefinition().getName() + "</b>";
      throw new ProcessEmptyAssigneesListException(errMsg);
    }
    processStep.getProcessMandatoryFieldsDefinition().getAssignees().clear();
    processStep.getProcessMandatoryFieldsDefinition().setAssignees(mandatoryFieldsAssignees);
  }

  private List<TeamMember> syncProcessAssignee(List<TeamMember> validators, List<TeamGroup> teamGroupList) {
    Set<Long> teamMembersId = new HashSet<>();
    teamGroupList.forEach(teamGroup -> teamGroup.getTeamMemberList().forEach(teamMember -> teamMembersId.add(teamMember.getId())));
    List<TeamMember> resultTeamMembers = validators.stream().filter(teamMemberDto -> teamMembersId.contains(teamMemberDto.getId()))
        .toList();
    return resultTeamMembers;
  }

  private void deleteDefaultTeamSetting() {
    List<Office> allOffices = (List<Office>) officeRepository.findAll();
    for (Office office : allOffices) {
      office.getDefaultTeamMembers().clear();
    }
    officeRepository.saveAll(allOffices);
    teamMemberInstanceRepository.deleteByDynamicDealTeamIsNullAndActiveTrue();
  }

  @Override
  public TeamDefinitionDto getLastTeamDefinitionByCustomWorkflow(Long customWorkflowId) {
    Optional<CustomWorkflow> customWorkflow = customWorkflowRepository.findById(customWorkflowId);
    TeamDefinition teamDefinition = new TeamDefinition();
    if (customWorkflow.isPresent()) {
      teamDefinition = customWorkflow.get().getTeamDefinition();
    }
    return workflowDefinitionMapper.teamDefinitionToTeamDefinitionDto(teamDefinition);
  }

  @Override
  public List<TeamGroupDto> getTeamDefinitionByWorkflowDefinition(Long customWorkflowId) {
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(customWorkflowId).orElse(null);
    TeamDefinition teamDefinition = workflowDefinition != null ? workflowDefinition.getCustomWorkflow().getTeamDefinition() : null;

    List<TeamGroup> teamGroupList = new ArrayList<>();
    if (teamDefinition != null) {
      teamGroupList = teamDefinition.getTeamGroupList();
    }
    return workflowDefinitionMapper.teamGroupListToTeamGroupDtoList(teamGroupList);
  }

  @SuppressWarnings("Duplicates")
  @Override
  @Transactional
  public DynamicDealTeamDto updateDynamicDealTeam(DynamicDealTeamDto dynamicDealTeamDto) throws DealTeamNotFoundException {

    DynamicDealTeam dynamicDealTeam;

    if (dynamicDealTeamDto.getId() == null) {
      throw new DealTeamNotFoundException();
    }
    dynamicDealTeam = dynamicDealTeamRepository.findById(dynamicDealTeamDto.getId()).orElse(null);
    Deal deal = dynamicDealTeam.getDeal();
    auditUtils.activateDealAudit(deal);
    Set<UserDynamicLink> oldDynamicLinks = new HashSet<>();
    List<TeamMemberInstance> newInstances = workflowDefinitionMapper.teamMemberInstanceDtoListToTeamMemberInstanceList(
        dynamicDealTeamDto.getTeamMemberInstanceList());
    if (dynamicDealTeam.getId() != null) {
      oldDynamicLinks.addAll(getOldDynamicLinksFromDynamicDealTeam(dynamicDealTeamDto.getDealId()));
      deactivateDynamicDealTeamMembers(dynamicDealTeam);
      dynamicDealTeam.getTeamMembers().clear();
    }

    List<DynamicValidationRequest> allValidationRequestsToUpdate = new ArrayList<>();
    Map<TeamMember, AIUserDto> simpleRoleToOldUser = extractSimpleRole(dynamicDealTeam.getTeamMembers());
    Map<TeamMember, AIUserDto> simpleRoleToNewUser = extractSimpleRole(newInstances);
    for (Map.Entry<TeamMember, AIUserDto> simpleRoleNewAffectation : simpleRoleToNewUser.entrySet()) {
      AIUserDto newUserDto = simpleRoleNewAffectation.getValue();
      AIUserDto oldUserDto = simpleRoleToOldUser.get(simpleRoleNewAffectation.getKey());
      if (oldUserDto != null) {
        if (!newUserDto.getId().equals(oldUserDto.getId())) {
          AIUser newUser = aiUserRepository.findById(newUserDto.getId()).orElse(null);
          AIUser oldUser = aiUserRepository.findById(oldUserDto.getId()).orElse(null);
          List<DynamicValidationRequest> validationRequestsByUser = new ArrayList<>(
              dynamicValidationRequestRepository.findByWorkflowInstance_DynamicLifeCycle_DealIdAndValidatorAndStatus(deal.getId(), oldUser,
                  TaskStatusEnum.NOT_ANSWERED));
          for (DynamicValidationRequest validationRequest : validationRequestsByUser) {
            validationRequest.setValidator(newUser);
          }
          allValidationRequestsToUpdate.addAll(validationRequestsByUser);
        }
      }
    }
    dynamicValidationRequestRepository.saveAll(allValidationRequestsToUpdate);

    List<TeamMemberInstance> teamMemberInstancesToSave = new ArrayList<>();
    for (TeamMemberInstance newInstance : newInstances) {
      if (newInstance.getConcreteUser() != null) {
        TeamMember teamMember = teamMemberRepository.findById(newInstance.getTeamMember().getId()).orElse(null);
        AIUser aiUser = aiUserRepository.findById(newInstance.getConcreteUser().getId()).orElse(null);
        newInstance.setTeamMember(teamMember);
        newInstance.setConcreteUser(aiUser);
        newInstance.setDynamicDealTeam(dynamicDealTeam);
        teamMemberInstancesToSave.add(newInstance);
      }
    }
    Set<UserDynamicLink> newDynamicLinks = getNewDynamicLinksFromDynamicTeam(teamMemberInstancesToSave);
    userDynamicLinkRepository.deleteAll(oldDynamicLinks);
    userDynamicLinkRepository.saveAll(newDynamicLinks);
    teamMemberInstanceRepository.saveAll(teamMemberInstancesToSave);
    dynamicDealTeam.addTeamMemberInstances(teamMemberInstancesToSave);
    dynamicDealTeamRepository.save(dynamicDealTeam);
    teamMapService.updateDealTeamMap(dynamicDealTeam);
    return workflowDefinitionMapper.dynamicDealTeamToDynamicDealTeamDto(dynamicDealTeam);
  }

  private Set<UserDynamicLink> getOldDynamicLinksFromDynamicDealTeam(Long dealId) {
    Set<UserDynamicLink> dynamicLinks = userDynamicLinkRepository.findByDealId(dealId);
    return dynamicLinks;
  }

  private Set<UserDynamicLink> getNewDynamicLinksFromDynamicTeam(List<TeamMemberInstance> teamMemberInstances) {
    Set<UserDynamicLink> dynamicLinks = new HashSet<>();
    teamMemberInstances.stream().filter(teamMemberInstance -> teamMemberInstance.isActive()).collect(Collectors.toList())
        .forEach(teamMemberInstance -> {
          UserDynamicLink userDynamicLink = new UserDynamicLink();
          if (teamMemberInstance.getDynamicDealTeam() != null) {
            Deal teamMemberInstanceDeal = teamMemberInstance.getDynamicDealTeam().getDeal();
            if (teamMemberInstanceDeal != null) {
              userDynamicLink.setDeal(teamMemberInstanceDeal);
              userDynamicLink.setEntityName(teamMemberInstanceDeal.getDealShortName());
              userDynamicLink.setEntityType(AfricinvestEntityEnumType.DEAL);
              userDynamicLink.setLinkScopeType(UserLinkTypeScopeEnum.DEAL_TEAM_MEMBER);
              userDynamicLink.setTeamGroup(getTeamGroupFromTeamMember(teamMemberInstance.getTeamMember()));
              userDynamicLink.setTeamMember(teamMemberInstance.getTeamMember());
            }
          }
          if (userDynamicLink.getDeal() != null) {
            AIUser user = teamMemberInstance.getConcreteUser();
            if (user != null) {
              userDynamicLink.setUser(user);
              dynamicLinks.add(userDynamicLink);
            }
          }
        });
    return dynamicLinks;

  }

  public TeamGroup getTeamGroupFromTeamMember(TeamMember teamMember) {
    TeamGroup teamGroup = teamMember.getTeamGroupList().stream().max(Comparator.comparingLong(TeamGroup::getId)).orElse(null);
    return teamGroup;
  }

  private void deactivateDynamicDealTeamMembers(DynamicDealTeam dynamicDealTeam) {
    List<TeamMemberInstance> instances = new ArrayList<>(dynamicDealTeam.getTeamMembers());
    instances.forEach(teamMemberInstance -> {
      teamMemberInstance.setActive(false);
      teamMemberInstance.setDynamicDealTeam(null);
    });
    teamMemberInstanceRepository.saveAll(instances);
  }

  private Map<TeamMember, AIUserDto> extractSimpleRole(List<TeamMemberInstance> teamMembers) {
    Map<TeamMember, AIUserDto> result = new HashMap<>();
    for (TeamMemberInstance member : teamMembers) {
      if ((member.getTeamMember().getType() == TeamMemberType.Simple) && (member.getConcreteUser() != null)) {
        result.put(member.getTeamMember(), aiUserMapper.aiUsertoAIUserDto(member.getConcreteUser()));
      }
    }
    return result;
  }

  @Override
  public DynamicDealTeamDto getDynamicDealTeamByDeal(Long dealId, Integer revisionId) {
    Deal deal = dealService.findDealFromRepository(dealId, revisionId);
    DynamicDealTeam dynamicDealTeam = deal.getDynamicDealTeam();
    if (dynamicDealTeam == null) {
      dynamicDealTeam = new DynamicDealTeam();
    } else {
      dynamicDealTeam.getTeamMembers().removeIf(teamMemberInstance -> !teamMemberInstance.isActive());
    }
    return workflowDefinitionMapper.dynamicDealTeamToDynamicDealTeamDto(dynamicDealTeam);
  }
  @Override
  public List<TeamMemberModelDTO> getDynamicDealTeamModelByDeal(Long dealId, Integer revisionId) {
    Deal deal = dealService.findDealFromRepository(dealId, revisionId);
    DynamicDealTeam dynamicDealTeam = deal.getDynamicDealTeam();
    if (dynamicDealTeam == null) return new ArrayList<>();
    dynamicDealTeam.getTeamMembers().removeIf(instance -> !instance.isActive());
    return dynamicDealTeam.getTeamMembers()
            .stream()
            .map(instance -> workflowDefinitionMapper.teamMemberInstanceToModelDto(instance))
            .collect(Collectors.toList());
  }

  private void saveTeamGroups(List<TeamGroup> teamGroups) {
    for (TeamGroup teamGroup : teamGroups) {
      this.teamMemberRepository.saveAll(teamGroup.getTeamMemberList());
    }
    this.teamGroupRepository.saveAll(teamGroups);
  }
}
