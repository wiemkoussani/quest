package com.africinvest.migration.partitions.bloc62;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.relations.UserDynamicLink;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamGroup;
import com.africinvest.erp.domain.workflow.TeamMember;
import com.africinvest.erp.dto.relations.UserLinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.relations.UserDynamicLinkRepository;
import com.africinvest.erp.repository.workflow.TeamGroupRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_311_0__AddUserDynamicLinkToUserRelatedToDealOrFund extends BaseJavaMigration {

  private final TeamGroupRepository teamGroupRepository = SpringUtility.getBean(TeamGroupRepository.class);
  private final DealRepository dealRepository = SpringUtility.getBean(DealRepository.class);
  private final UserDynamicLinkRepository userDynamicLinkRepository = SpringUtility.getBean(UserDynamicLinkRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    Set<UserDynamicLink> dynamicLinks = new HashSet<>();
    Set<UserDynamicLink> savedDynamicLinks = userDynamicLinkRepository.findAll().stream().collect(Collectors.toSet());
    teamGroupRepository.findAll().forEach(teamGroup -> {
      teamGroup.getTeamMemberList().forEach(teamMember -> {
        teamMember.getTeamMemberInstances().stream().filter(teamMemberInstance -> teamMemberInstance.isActive()).collect(Collectors.toSet())
            .forEach(teamMemberInstance -> {
              UserDynamicLink dynamicLink = new UserDynamicLink();
              dynamicLink.setTeamGroup(getTeamGroupFromTeamMember(teamMember, teamGroup));
              if (teamMemberInstance.getDynamicFundTeam() != null) {
                Fund teamMemberInstanceFund = teamMemberInstance.getDynamicFundTeam().getFund();
                if (teamMemberInstanceFund != null) {
                  dynamicLink.setFund(teamMemberInstanceFund);
                  dynamicLink.setEntityName(teamMemberInstanceFund.getName());
                  dynamicLink.setEntityType(AfricinvestEntityEnumType.FUND);
                  dynamicLink.setLinkScopeType(UserLinkTypeScopeEnum.FUND_TEAM_MEMBER);
                }
              }
              if (teamMemberInstance.getDynamicDealTeam() != null) {
//                Deal teamMemberInstanceDeal = teamMemberInstance.getDynamicDealTeam().getDeal();
                List<Deal> teamMemberInstanceDeals = dealRepository.findByDynamicDealTeam_id(
                    teamMemberInstance.getDynamicDealTeam().getId());
                if (teamMemberInstanceDeals.size() > 1) {
                  throw new RuntimeException("More than one deal was found linked to same Dynamic Deal Team");
                }
                if (teamMemberInstanceDeals.size() == 1) {
                  dynamicLink.setDeal(teamMemberInstanceDeals.get(0));
                  dynamicLink.setEntityName(teamMemberInstanceDeals.get(0).getDealShortName());
                  dynamicLink.setEntityType(AfricinvestEntityEnumType.DEAL);
                  dynamicLink.setLinkScopeType(UserLinkTypeScopeEnum.DEAL_TEAM_MEMBER);
                }
              }
              dynamicLink.setTeamMember(teamMember);
              if (teamMemberInstance.getDynamicFundTeam() != null || teamMemberInstance.getDynamicDealTeam() != null) {
                AIUser user = teamMemberInstance.getConcreteUser();
                if (user != null && (dynamicLink.getDeal() != null || dynamicLink.getFund() != null)) {
                  dynamicLink.setUser(user);
                  if (!savedDynamicLinks.contains(dynamicLink)) {
                    dynamicLinks.add(dynamicLink);
                  }
                }
              }
            });
      });
    });
    userDynamicLinkRepository.saveAll(dynamicLinks);
  }

  public TeamGroup getTeamGroupFromTeamMember(TeamMember teamMember, TeamGroup teamGroup) {
    Optional<TeamGroup> maxIdTeamGroup = teamMember.getTeamGroupList().stream().max(Comparator.comparingLong(TeamGroup::getId));
    if (maxIdTeamGroup.isPresent()) {
      TeamGroup teamGroupWithHighestId = maxIdTeamGroup.get();
      return teamGroupWithHighestId;
    }
    return teamGroup;
  }

}
