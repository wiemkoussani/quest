package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.fund.DynamicFundTeam;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.relations.UserDynamicLink;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamDefinition;
import com.africinvest.erp.domain.workflow.TeamGroup;
import com.africinvest.erp.domain.workflow.TeamMember;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.dto.fund.DynamicFundTeamDto;
import com.africinvest.erp.dto.relations.UserLinkTypeScopeEnum;
import com.africinvest.erp.dto.team.TeamDefinitionDto;
import com.africinvest.erp.dto.team.TeamGroupDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.TeamDefinitionMembershipEnum;
import com.africinvest.erp.repository.fund.DynamicFundTeamRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.relations.UserDynamicLinkRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.TeamDefinitionRepository;
import com.africinvest.erp.repository.workflow.TeamGroupRepository;
import com.africinvest.erp.repository.workflow.TeamMemberInstanceRepository;
import com.africinvest.erp.repository.workflow.TeamMemberRepository;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Fund.IFundTeamService;
import com.africinvest.erp.service.accessRights.ITeamMapService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class FundTeamServiceImpl implements IFundTeamService {

  private final FundRepository fundRepository;

  @Lazy
  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final TeamDefinitionRepository teamDefinitionRepository;

  private final TeamGroupRepository teamGroupRepository;

  private final TeamMemberRepository teamMemberRepository;

  private final AIUserRepository userRepository;

  private final DynamicFundTeamRepository dynamicFundTeamRepository;

  private final TeamMemberInstanceRepository teamMemberInstanceRepository;

  private final IFundService fundService;

  private final UserDynamicLinkRepository userDynamicLinkRepository;

  private ITeamMapService teamMapService;

  @Override
  @Transactional
  public void saveTeamDefinition(List<TeamGroupDto> teamGroupsDto) {
    List<TeamGroup> teamGroups = workflowDefinitionMapper.teamGroupDtoListToTeamGroupList(teamGroupsDto);
    TeamDefinition teamDefinition = teamDefinitionRepository.findFirst1ByRelatedToOrderByCreationDateDesc(
        TeamDefinitionMembershipEnum.FUND);
    List<TeamGroup> oldTeamGroups = teamDefinition.getTeamGroupList();

    deleteExtraTeamMemberInstances(oldTeamGroups, teamGroups);
    deleteExtraTeamGroups(oldTeamGroups, teamGroups);
    deleteExtraTeamMembers(oldTeamGroups, teamGroups);

    final Date creationDate = new Date();
    teamDefinition.setCreationDate(creationDate);
    this.saveTeamGroups(teamGroups);
    teamDefinition.setTeamGroupList(teamGroups);
    teamDefinition.setRelatedTo(TeamDefinitionMembershipEnum.FUND);
    updateUserDynamicLinkSubType();
    teamDefinitionRepository.save(teamDefinition);
  }

  public void updateUserDynamicLinkSubType() {
    List<UserDynamicLink> userDynamicLinks = userDynamicLinkRepository.findAll();
    for (UserDynamicLink userDynamicLink : userDynamicLinks) {
      userDynamicLink.updateLinkSubType();
    }
    userDynamicLinkRepository.saveAll(userDynamicLinks);
  }

  public void deleteExtraTeamGroups(List<TeamGroup> oldTeamGroups, List<TeamGroup> teamGroups) {
    Set<Long> teamGroupIds = teamGroups.stream().map(TeamGroup::getId).collect(Collectors.toSet());
    teamGroupIds.add(-1L);
    Set<Long> teamGroupListTobeDeleted = oldTeamGroups.stream().map(TeamGroup::getId).filter(id -> !teamGroupIds.contains(id))
        .collect(Collectors.toSet());
    userDynamicLinkRepository.deleteByTeamGroupIdIn(teamGroupListTobeDeleted);
    teamGroupRepository.deleteByIdIn(teamGroupListTobeDeleted);
  }

  public void deleteExtraTeamMembers(List<TeamGroup> oldTeamGroups, List<TeamGroup> teamGroups) {
    Set<Long> teamMemberIds = teamGroups.stream().map(TeamGroup::getTeamMemberList).flatMap(Collection::stream).map(TeamMember::getId)
        .collect(Collectors.toSet());
    teamMemberIds.add(-1L);
    Set<Long> teamMemberListTobeDeleted = oldTeamGroups.stream().map(TeamGroup::getTeamMemberList).flatMap(Collection::stream)
        .map(TeamMember::getId).filter(id -> !teamMemberIds.contains(id)).collect(Collectors.toSet());

    userDynamicLinkRepository.deleteByTeamMemberIdIn(teamMemberListTobeDeleted);
    teamMemberRepository.deleteByIdIn(teamMemberListTobeDeleted);
  }

  public void deleteExtraTeamMemberInstances(List<TeamGroup> oldTeamGroups, List<TeamGroup> teamGroups) {
    Set<Long> teamMemberIds = teamGroups.stream().map(TeamGroup::getTeamMemberList).flatMap(Collection::stream).map(TeamMember::getId)
        .collect(Collectors.toSet());
    teamMemberIds.add(-1L);
    Set<Long> teamMemberListTobeDeleted = oldTeamGroups.stream().map(TeamGroup::getTeamMemberList).flatMap(Collection::stream)
        .map(TeamMember::getId).filter(id -> !teamMemberIds.contains(id)).collect(Collectors.toSet());

    teamMemberInstanceRepository.deleteByTeamMemberIdIn(teamMemberListTobeDeleted);
  }


  public void saveTeamGroups(List<TeamGroup> teamGroups) {
    for (TeamGroup teamGroup : teamGroups) {
      teamMemberRepository.saveAll(teamGroup.getTeamMemberList());
    }
    teamGroupRepository.saveAll(teamGroups);
  }

  @Override
  public TeamDefinitionDto getLastTeamDefinition() {
    TeamDefinition teamDefinition = teamDefinitionRepository.findFirst1ByRelatedToOrderByCreationDateDesc(
        TeamDefinitionMembershipEnum.FUND);
    return workflowDefinitionMapper.teamDefinitionToTeamDefinitionDto(teamDefinition);
  }


  @Override
  @Transactional
  public DynamicFundTeamDto updateDynamicFundTeam(DynamicFundTeamDto dynamicFundTeamDto) {
    DynamicFundTeam dynamicFundTeam;
    TeamDefinition teamDefinition;
    teamDefinition = teamDefinitionRepository.findFirst1ByRelatedToOrderByCreationDateDesc(TeamDefinitionMembershipEnum.FUND);
    Fund fund = fundRepository.findById(dynamicFundTeamDto.getFundId()).orElse(null);
    fund.setAuditField(!fund.isAuditField());
    Set<UserDynamicLink> oldDynamicLinks = new HashSet<>();
    if (dynamicFundTeamDto.getId() == null) {
      dynamicFundTeam = new DynamicFundTeam();
      dynamicFundTeam.setFund(fund);
      dynamicFundTeam.setTeamDefinition(teamDefinition);
      dynamicFundTeam = dynamicFundTeamRepository.save(dynamicFundTeam);
    } else {
      dynamicFundTeam = dynamicFundTeamRepository.findById(dynamicFundTeamDto.getId()).orElse(null);
      oldDynamicLinks.addAll(getOldDynamicLinksFromDynamicFundTeam(dynamicFundTeamDto.getFundId()));
      deactivateDynamicFundTeamMembers(dynamicFundTeam);
      dynamicFundTeam.getTeamMembers().clear();
      // teamMemberInstanceRepository.deleteAll(instances);
    }
    List<TeamMemberInstance> newInstances = workflowDefinitionMapper.teamMemberInstanceDtoListToTeamMemberInstanceList(
        dynamicFundTeamDto.getTeamMemberInstanceList());

    List<TeamMemberInstance> teamMemberInstancesToSave = new ArrayList<>();
    for (TeamMemberInstance newInstance : newInstances) {
      if (newInstance.getConcreteUser() != null) {
        TeamMember teamMember = teamMemberRepository.findById(newInstance.getTeamMember().getId()).orElse(null);
        AIUser aiUser = userRepository.findById(newInstance.getConcreteUser().getId()).orElse(null);
        newInstance.setTeamMember(teamMember);
        newInstance.setConcreteUser(aiUser);
        newInstance.setDynamicFundTeam(dynamicFundTeam);
        teamMemberInstancesToSave.add(newInstance);
      }
    }
    teamMemberInstancesToSave = (List<TeamMemberInstance>) teamMemberInstanceRepository.saveAll(teamMemberInstancesToSave);
    Set<UserDynamicLink> newDynamicLinks = getNewDynamicLinksFromDynamicTeam(teamMemberInstancesToSave, dynamicFundTeamDto.getFundId());
    userDynamicLinkRepository.deleteAll(oldDynamicLinks);
    userDynamicLinkRepository.saveAll(newDynamicLinks);
    dynamicFundTeam.setTeamMembers(teamMemberInstancesToSave);
    dynamicFundTeam = dynamicFundTeamRepository.save(dynamicFundTeam);
    teamMapService.updateFundTeamMap(dynamicFundTeam);
    fund.setDynamicTeam(dynamicFundTeam);
    fundRepository.save(fund);

    return workflowDefinitionMapper.dynamicFundTeamToDynamicFundTeamDto(dynamicFundTeam);
  }

  private Set<UserDynamicLink> getOldDynamicLinksFromDynamicFundTeam(Long fundId) {
    Set<UserDynamicLink> dynamicLinks = userDynamicLinkRepository.findByFundId(fundId);
    return dynamicLinks;
  }

  private Set<UserDynamicLink> getNewDynamicLinksFromDynamicTeam(List<TeamMemberInstance> teamMemberInstances,
      Long fundId) {
    Set<UserDynamicLink> dynamicLinks = new HashSet<>();
    teamMemberInstances.stream().filter(teamMemberInstance -> teamMemberInstance.isActive()).collect(Collectors.toSet())
        .forEach(teamMemberInstance -> {
          UserDynamicLink dynamicLink = new UserDynamicLink();
          if (teamMemberInstance.getDynamicFundTeam() != null) {
            Fund teamMemberInstanceFund = teamMemberInstance.getDynamicFundTeam().getFund();
            if (teamMemberInstanceFund != null && teamMemberInstanceFund.getId().equals(fundId)) {
              dynamicLink.setFund(teamMemberInstanceFund);
              dynamicLink.setEntityName(teamMemberInstanceFund.getName());
              dynamicLink.setEntityType(AfricinvestEntityEnumType.FUND);
              dynamicLink.setLinkScopeType(UserLinkTypeScopeEnum.FUND_TEAM_MEMBER);
              dynamicLink.setTeamGroup(getTeamGroupFromTeamMember(teamMemberInstance.getTeamMember()));
              dynamicLink.setTeamMember(teamMemberInstance.getTeamMember());
            }
          }
          if (dynamicLink.getFund() != null) {
            AIUser user = teamMemberInstance.getConcreteUser();
            if (user != null) {
              dynamicLink.setUser(user);
              dynamicLinks.add(dynamicLink);
            }
          }
        });
    return dynamicLinks;

  }

  public TeamGroup getTeamGroupFromTeamMember(TeamMember teamMember) {
    TeamGroup teamGroup = teamMember.getTeamGroupList().stream().max(Comparator.comparingLong(TeamGroup::getId)).orElse(null);
    return teamGroup;
  }

  private void deactivateDynamicFundTeamMembers(DynamicFundTeam dynamicFundTeam) {
    List<TeamMemberInstance> instances = new ArrayList<>(dynamicFundTeam.getTeamMembers());
    instances.stream().forEach(teamMemberInstance -> {
      teamMemberInstance.setActive(false);
      teamMemberInstance.setDynamicDealTeam(null);
    });
    teamMemberInstanceRepository.saveAll(instances);
  }


  @Override
  public DynamicFundTeamDto getDynamicFundTeam(Long fundId, Integer revisionId) {
    Fund fund = fundService.findFundFromRepository(fundId, revisionId);
    DynamicFundTeam dynamicFundTeam = fund.getDynamicTeam();

    if (dynamicFundTeam == null) {
      dynamicFundTeam = new DynamicFundTeam();
    } else {
      dynamicFundTeam.getTeamMembers().removeIf(teamMemberInstance -> !teamMemberInstance.isActive());
    }
    return workflowDefinitionMapper.dynamicFundTeamToDynamicFundTeamDto(dynamicFundTeam);
  }
}
