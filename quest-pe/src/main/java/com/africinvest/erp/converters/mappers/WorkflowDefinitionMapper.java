package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.deal.TeamMemberModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.WorkflowDefinitionMapperService;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.deal.DynamicLifeCycle;
import com.africinvest.erp.domain.fund.DynamicFundTeam;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.company.CompanyStatusConfigDto;
import com.africinvest.erp.dto.company.CompanyStatusDefinitionDto;
import com.africinvest.erp.agentic.model.deal.DealWorkflowDetailsModelDTO;
import com.africinvest.erp.dto.deal.DynamicDealTeamDto;
import com.africinvest.erp.dto.fund.DynamicFundTeamDto;
import com.africinvest.erp.dto.task.DynamicMoreInformationRequestDto;
import com.africinvest.erp.dto.task.DynamicValidationRequestDto;
import com.africinvest.erp.dto.task.ValidationRequestModelDto;
import com.africinvest.erp.dto.team.*;
import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.views.DynamicLifeCycleView;
import com.africinvest.erp.views.DynamicLifeCycleView.CustomWorkflowView;
import com.africinvest.erp.views.DynamicLifeCycleView.WorkflowDefinitionView;
import com.africinvest.erp.views.DynamicLifeCycleView.WorkflowInstanceView;
import com.africinvest.erp.views.TeamMemberInstanceView;
import com.africinvest.erp.views.TeamMemberView;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

@Mapper(config = GlobalMapperConfig.class,
    uses = {AIUserMapper.class, WorkflowDefinitionMapperService.class,
        CustomChecklistMapper.class,
        ParameterMapper.class, DealOverviewMapper.class,
        ProfileMapper.class, ProcessDefinitionMapper.class,})
public interface WorkflowDefinitionMapper {

  TransitionSnapshot transitionSnapshotDtoToTransitionSnapshot(
      TransitionSnapshotDto transitionSnapshotDto);

  TransitionSnapshotDto transitionSnapshotToTransitionSnapshotDto(
      TransitionSnapshot transitionSnapshot);

  @Mapping(target = "validator", source = "validator", qualifiedByName = "validatorToFullName")
  @Mapping(target = "requestedStatus", source = "requestedStatus.label")
  @Mapping(target = "validated", source = "status", qualifiedByName = "statusToValidated")
  ValidationRequestModelDto dynamicValidationRequestToValidationRequestModelDto(DynamicValidationRequest request);

  List<ValidationRequestModelDto> dynamicValidationRequestListToValidationRequestModelDtoList(List<DynamicValidationRequest> requests);

  @Mapping(target = "applicant", source = "applicant", qualifiedByName = "applicantToFullName")
  @Mapping(target = "currentStatus", source = "deal.dynamicLifeCycle.workflowInstance.currentStatus.label")
  @Mapping(target = "requestedStatus", source = "requestedStatus.label")
  @Mapping(target = "date", source = "date")
  @Mapping(target = "validationRequests", ignore = true)
  DealWorkflowDetailsModelDTO dynamicStatusModificationRequestToWorkflowDetailsModelDto(DynamicStatusModificationRequest request);

  @Named("applicantToFullName")
  default String applicantToFullName(AIUser applicant) {
    if (applicant == null) return null;
    return applicant.getFirstName() + " " + applicant.getLastName();
  }

  @Named("validatorToFullName")
  default String validatorToFullName(AIUser validator) {
    if (validator == null) return null;
    return validator.getFirstName() + " " + validator.getLastName();
  }

  CustomWorkflow customWorkflowDtoToCustomWorkflow(CustomWorkflowDto customWorkflowDto);

  List<CustomWorkflow> customWorkflowDtoListToCustomWorkflowList(
      List<CustomWorkflowDto> customWorkflowDtoList);

  CustomWorkflowDto customWorkflowToCustomWorkflowDto(CustomWorkflow customWorkflow);

  List<CustomWorkflowDto> customWorkflowListToCustomWorkflowDtoList(
      List<CustomWorkflow> customWorkflowList);

  @Mapping(target = "teamDefinition", ignore = true)
  WorkflowDefinition workflowDefinitionDtoToWorkflowDefinition(
      WorkflowDefinitionDto workflowDefinitionDto);

  @Mapping(target = "teamDefinition", ignore = true)
  WorkflowDefinitionDto workflowDefinitionToWorkflowDefinitionDto(
      WorkflowDefinition workflowDefinition);

  WorkflowDefinitionShortDto workflowDefinitionToWorkflowDefinitionShortDto(
      WorkflowDefinition workflowDefinition);

  List<WorkflowDefinitionShortDto> workflowDefinitionListToWorkflowDefinitionShortDtoList(
      List<WorkflowDefinition> workflowDefinitionList);

  TeamDefinitionDto teamDefinitionToTeamDefinitionDto(TeamDefinition teamDefinition);

  TeamDefinition teamDefinitionDtoToTeamDefinition(TeamDefinitionDto teamDefinitionDto);

  //  TODO: check recursive loop
  @Mapping(source = "originalStatus", target = "originalStatus", qualifiedByName = "statusToStatusDtoRecursive")
  StatusDto statusToStatusDto(Status status);

  @Named("statusToStatusDtoIgnoreOriginal")
  @Mapping(target = "originalStatus", ignore = true)
  StatusDto statusToStatusDtoIgnoreOriginal(Status status);

  //  TODO: check recursive loop
  @Mapping(source = "originalStatus", target = "originalStatus", qualifiedByName = "statusDtoToStatusRecursive")
  Status statusDtoToStatus(StatusDto statusDto);

  @Named("statusDtoToStatusIgnoreOriginal")
  @Mapping(source = "originalStatus", target = "originalStatus", qualifiedByName = "statusDtoToStatusRecursive")
  Status statusDtoToStatusIgnoreOriginal(StatusDto statusDto);

  List<StatusDto> statusListToStatusDtoList(List<Status> statusList);

  StatusModelDTO statusToStatusModelDTO(Status status);

  List<StatusModelDTO> statusListToStatusModelDtoList(List<Status> statusList);


  @Mapping(source = "teamMember.label", target = "label")
  @Mapping(source = "teamMember.type", target = "type")
  @Mapping(source = "teamMember.boardMember", target = "boardMember")
  @Mapping(source = "teamMember.investmentTeamMember", target = "investmentTeamMember")
  @Mapping(
          target = "positions",
          expression = "java(teamMemberInstance.getTeamMember().getPositions() == null ? null : teamMemberInstance.getTeamMember().getPositions().stream().map(p -> p.getValue()).toList())"
  )
  @Mapping(source = "concreteUser.firstName", target = "firstname")
  @Mapping(source = "concreteUser.lastName", target = "lastname")
  TeamMemberModelDTO teamMemberInstanceToModelDto(TeamMemberInstance teamMemberInstance);
  @AfterMapping
  default void sortStatusDtoList(@MappingTarget List<StatusDto> statusDtoList) {
    statusDtoList.sort(Comparator.comparing(StatusDto::getRank));
  }

  StatusGroupDto statusGroupToStatusGroupDto(StatusGroup statusGroup);

  StatusGroup statusGroupDtoToStatusGroup(StatusGroupDto statusGroupDto);

  List<Status> statusDtoListToStatusList(List<StatusDto> statusDtoList);

  @Mapping(target = "dynamicCompanyKeyDatesMandatoryFields", source = "companyKeyDateMandatoryFields", qualifiedByName = "companyKeyDateParameterListToLongList")
  @Mapping(target = "dynamicDealMainTermMandatoryFields", source = "dealMainTermsMandatoryFields", qualifiedByName = "mainTermsMandatoryFieldListToLongList")
  TransitionItemDto transitionItemToTransitionItemDto(TransitionItem transitionItem);

  @Mapping(target = "companyKeyDateMandatoryFields", source = "dynamicCompanyKeyDatesMandatoryFields", qualifiedByName = "longListToCompanyKeyDateParameterList")
  @Mapping(target = "dealMainTermsMandatoryFields", source = "dynamicDealMainTermMandatoryFields", qualifiedByName = "longListToMainTermsMandatoryFieldList")
  TransitionItem transitionItemDtoToTransitionItem(TransitionItemDto transitionItemDto);

  List<TransitionItem> transitionItemDtoListToTransitionItemList(
      List<TransitionItemDto> transitionItemDtoList);

  List<TransitionItemDto> transitionItemListToTransitionItemListDto(
      List<TransitionItem> transitionItemList);

  HistoryConfigItemDto workflowDefinitionToHistoryConfigItemDto(
      WorkflowDefinition workflowDefinition);

  TeamGroup teamGroupDtoToTeamGroup(TeamGroupDto teamGroupDto);

  TeamGroupDto teamGroupToTeamGroupDto(TeamGroup teamGroup);

  @Mapping(target = "teamMemberList", source = "teamMemberList", qualifiedByName = "teamMemberDtoSetToTeamMemberSet")
  List<TeamGroup> teamGroupDtoListToTeamGroupList(List<TeamGroupDto> teamGroupDtoList);

  List<TeamGroupDto> teamGroupListToTeamGroupDtoList(List<TeamGroup> teamGroupList);

  TeamMember teamMemberDtoToTeamMember(TeamMemberDto teamMemberDto);

  TeamMemberDto teamMemberToTeamMemberDto(TeamMember teamMember);

  List<TeamMember> teamMemberDtoListToTeamMemberList(List<TeamMemberDto> teamMemberDtoList);

  List<TeamMemberDto> teamMemberListToTeamMemberDtoList(List<TeamMember> teamMemberList);

  DynamicLifeCycleDto dynamicLifeCycleToDynamicLifeCycleDto(DynamicLifeCycle dynamicLifeCycle);

  WorkflowInstanceDto workflowInstanceToWorkflowInstanceDto(WorkflowInstance workflowInstance);

  TeamMemberInstance teamMemberInstanceDtoToTeamMemberInstance(
      TeamMemberInstanceDto teamMemberInstanceDto);

  TeamMemberInstanceDto teamMemberInstanceToTeamMemberInstanceDto(
      TeamMemberInstance teamMemberInstance);

  List<TeamMemberInstanceDto> teamMemberInstanceListToTeamMemberInstanceDtoList(
      List<TeamMemberInstance> teamMemberInstanceList);

  List<TeamMemberInstance> teamMemberInstanceDtoListToTeamMemberInstanceList(
      List<TeamMemberInstanceDto> teamMemberInstanceDtoList);

  List<DynamicValidationRequestDto> dynamicValidationRequestListToDynamicValidationRequestDtoList(
      List<DynamicValidationRequest> dynamicValidationRequestList);

  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", source = "specificType")
  @Mapping(target = "validated", source = "status", qualifiedByName = "statusToValidated")
  @Mapping(target = "dealName", source = "dynamicStatusModificationRequest.deal", qualifiedByName = "dealToDealShortName")
  DynamicValidationRequestDto dynamicValidationRequestToDynamicValidationRequestDto(
      DynamicValidationRequest dynamicValidationRequest);


  @Mapping(target = "deal", source = "deal")
  DynamicStatusModificationRequestDto dynamicStatusModificationRequestToDynamicStatusModificationRequestDto(
      DynamicStatusModificationRequest dynamicStatusModificationRequest);

  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", source = "specificType")
  DynamicMoreInformationRequestDto dynamicMoreInformationRequestToDynamicMoreInformationRequestDto(
      DynamicMoreInformationRequest dynamicMoreInformationRequest);

  List<DynamicMoreInformationRequestDto> dynamicMoreInformationRequestListToDynamicMoreInformationRequestDtoList(
      List<DynamicMoreInformationRequest> dynamicMoreInformationRequestList);

  CompanyStatusConfigDto companyStatusConfigToCompanyStatusConfigDto(
      CompanyStatusConfig companyStatusConfig);

  CompanyStatusConfig companyStatusConfigDtoToCompanyStatusConfig(
      CompanyStatusConfigDto companyStatusConfigDto);

  List<CompanyStatusConfigDto> companyStatusConfigListToCompanyStatusConfigDtoList(
      List<CompanyStatusConfig> companyStatusConfigList);

  List<CompanyStatusConfig> companyStatusConfigDtoListToCompanyStatusConfigList(
      List<CompanyStatusConfigDto> companyStatusConfigDtoList);

  CompanyStatusDefinitionDto companyStatusDefinitionToCompanyStatusDefinitionDto(
      CompanyStatusDefinition companyStatusDefinition);

  CompanyStatusDefinition companyStatusDefinitionDtoToCompanyStatusDefinition(
      CompanyStatusDefinitionDto companyStatusDefinitionDto);

  @Named("generateVersion")
  default String generateVersion(String version) {
    String result;
    int openParenthesesIndex = version.indexOf('(');
    if (openParenthesesIndex == -1) {
      result = version + " (1)";
    } else {
      int closeParenthesesIndex = version.indexOf(')');
      String versionName = version.substring(0, openParenthesesIndex);
      int versionCounter = Integer.parseInt(
          version.substring(openParenthesesIndex + 1, closeParenthesesIndex));
      versionCounter++;
      result = versionName + "(" + versionCounter + ")";
    }
    return result;
  }

  @Mapping(target = "dealId", source = "deal", qualifiedByName = "dealToDealId")
  @Mapping(target = "teamDefinitionId", source = "teamDefinition", qualifiedByName = "teamDefinitionToTeamDefinitionId")
  @Mapping(target = "teamMemberInstanceList", source = "teamMembers")
  DynamicDealTeamDto dynamicDealTeamToDynamicDealTeamDto(DynamicDealTeam dynamicDealTeam);

  WorkflowRule workflowRuleDtoToWorkflowRule(WorkflowRuleDto workflowRuleDto);

  WorkflowRuleDto workflowRuleToWorkflowRuleDto(WorkflowRule workflowRule);

  @Mapping(target = "fundId", source = "fund", qualifiedByName = "fundToFundId")
  @Mapping(target = "teamMemberInstanceList", source = "teamMembers")
  DynamicFundTeamDto dynamicFundTeamToDynamicFundTeamDto(DynamicFundTeam dynamicFundTeam);

  @Named("statusToStatusDtoRecursive")
  @Mapping(target = "originalStatus", ignore = true)
  StatusDto statusToStatusDtoRecursive(Status status);

  @Named("statusDtoToStatusRecursive")
  Status statusDtoToStatusRecursive(StatusDto statusDto);

  default Set<TeamMember> teamMemberDtoSetToTeamMemberSet(Set<TeamMemberDto> teamMembers) {
    if (teamMembers == null) {
      return null;
    }
    return teamMembers.stream()
        .map(this::teamMemberDtoToTeamMember)
        .collect(Collectors.toSet());
  }

  WorkflowDefinition workflowDefinitionViewToWorkflowDefinitionView(WorkflowDefinitionView workflowDefinition);

  WorkflowInstance workflowInstanceViewToWorkflowInstance(WorkflowInstanceView workflowInstanceView);

  CustomWorkflow CustomWorkflowViewToCustomWorkflow(CustomWorkflowView customWorkflowView);

  DynamicLifeCycle dynamicLifeCycleViewToDynamicLifeCycle(DynamicLifeCycleView dynamicLifeCycleView);

  TeamMemberInstance teamMemberInstanceViewToTeamMemberInstance(TeamMemberInstanceView teamMemberInstanceView);

  TeamMember teamMemberViewToTeamMember(TeamMemberView teamMemberView);

  @Named("copyDynamicStatusModificationRequest")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "checkListData", ignore = true)
  @Mapping(target = "deal", ignore = true)
  DynamicStatusModificationRequest copyDynamicStatusModificationRequest(
      DynamicStatusModificationRequest dynamicStatusModificationRequest);

}
