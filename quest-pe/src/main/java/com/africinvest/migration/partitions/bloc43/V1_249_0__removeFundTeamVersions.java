package com.africinvest.migration.partitions.bloc43;

import com.africinvest.erp.domain.fund.DynamicFundTeam;
import com.africinvest.erp.domain.workflow.TeamDefinition;
import com.africinvest.erp.domain.workflow.TeamGroup;
import com.africinvest.erp.domain.workflow.TeamMember;
import com.africinvest.erp.enumerations.TeamDefinitionMembershipEnum;
import com.africinvest.erp.repository.fund.DynamicFundTeamRepository;
import com.africinvest.erp.repository.workflow.TeamDefinitionRepository;
import com.africinvest.erp.repository.workflow.TeamGroupRepository;
import com.africinvest.erp.repository.workflow.TeamMemberInstanceRepository;
import com.africinvest.erp.repository.workflow.TeamMemberRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_249_0__removeFundTeamVersions extends BaseJavaMigration {

  private final TeamDefinitionRepository teamDefinitionRepository = SpringUtility.getBean(
      TeamDefinitionRepository.class);
  private final DynamicFundTeamRepository fundTeamRepository = SpringUtility.getBean(
      DynamicFundTeamRepository.class);

  private final TeamMemberInstanceRepository teamMemberInstanceRepository = SpringUtility.getBean(
      TeamMemberInstanceRepository.class);
  private final TeamMemberRepository teamMemberRepository = SpringUtility.getBean(
      TeamMemberRepository.class);
  private final TeamGroupRepository teamGroupRepository = SpringUtility.getBean(
      TeamGroupRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    TeamDefinition teamDefinition = teamDefinitionRepository.findFirst1ByRelatedToOrderByCreationDateDesc(
        TeamDefinitionMembershipEnum.FUND);
    Set<Long> teamGroupListTobeDeleted = new HashSet<>();
    Set<Long> teamMemberListTobeDeleted = new HashSet<>();
    fundTeamRepository.findAll().forEach(fundTeam -> {
      List<TeamGroup> oldTeamGroups = fundTeam.getTeamDefinition().getTeamGroupList();
      List<TeamGroup> teamGroups = teamDefinition.getTeamGroupList();

      Set<Long> teamGroupIds = teamGroups.stream().map(TeamGroup::getId).collect(Collectors.toSet());
      teamGroupIds.add(-1L);
      teamGroupListTobeDeleted.addAll(oldTeamGroups.stream().map(TeamGroup::getId)
          .filter(id -> !teamGroupIds.contains(id)).collect(Collectors.toSet()));

      Set<Long> teamMemberIds = teamGroups.stream().map(TeamGroup::getTeamMemberList).flatMap(Collection::stream).map(TeamMember::getId)
          .collect(Collectors.toSet());
      teamMemberIds.add(-1L);
      teamMemberListTobeDeleted.addAll(oldTeamGroups.stream().map(TeamGroup::getTeamMemberList)
          .flatMap(Collection::stream).map(TeamMember::getId).filter(id -> !teamMemberIds.contains(id)).collect(Collectors.toSet()));
      updateFundTeam(fundTeam, teamDefinition);
    });
    teamDefinitionRepository.findAllByRelatedToOrderByCreationDateDesc(TeamDefinitionMembershipEnum.FUND).stream().forEach(
        teamDefinition1 -> {
          if (teamDefinition1.getId() != teamDefinition.getId()) {
            List<TeamGroup> oldTeamGroups = teamDefinition1.getTeamGroupList();
            List<TeamGroup> teamGroups = teamDefinition.getTeamGroupList();

            Set<Long> teamGroupIds = teamGroups.stream().map(TeamGroup::getId).collect(Collectors.toSet());
            teamGroupIds.add(-1L);
            teamGroupListTobeDeleted.addAll(oldTeamGroups.stream().map(TeamGroup::getId)
                .filter(id -> !teamGroupIds.contains(id)).collect(Collectors.toSet()));

            Set<Long> teamMemberIds = teamGroups.stream().map(TeamGroup::getTeamMemberList).flatMap(Collection::stream)
                .map(TeamMember::getId)
                .collect(Collectors.toSet());
            teamMemberIds.add(-1L);
            teamMemberListTobeDeleted.addAll(oldTeamGroups.stream().map(TeamGroup::getTeamMemberList)
                .flatMap(Collection::stream).map(TeamMember::getId).filter(id -> !teamMemberIds.contains(id)).collect(Collectors.toSet()));

            teamDefinitionRepository.delete(teamDefinition1);
          }
        }
    );
    teamMemberInstanceRepository.deleteByTeamMemberIdIn(teamMemberListTobeDeleted);
    teamGroupRepository.deleteByIdIn(teamGroupListTobeDeleted);
    teamMemberRepository.deleteByIdIn(teamMemberListTobeDeleted);
  }


  public void updateFundTeam(DynamicFundTeam dynamicFundTeam, TeamDefinition teamDefinition) {
    if (dynamicFundTeam.getTeamDefinition().getId() == teamDefinition.getId()) {
      return;
    }
    TeamDefinition oldTeamDefinition = dynamicFundTeam.getTeamDefinition();
    dynamicFundTeam.setTeamDefinition(teamDefinition);
    fundTeamRepository.save(dynamicFundTeam);
    teamDefinitionRepository.delete(oldTeamDefinition);
  }

}
