package com.africinvest.erp.service.impl.DynamicLink;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.relations.UserDynamicLink;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamGroup;
import com.africinvest.erp.domain.workflow.TeamMember;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.dto.relations.UserLinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.relations.UserDynamicLinkRepository;
import com.africinvest.erp.service.DynamicLink.IDealDynamicLinkService;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class DealDynamicLinkServiceImpl implements IDealDynamicLinkService {

  private final UserDynamicLinkRepository userDynamicLinkRepository;

  @Override
  public void saveUserDynamicLinks(List<TeamMemberInstance> teamMemberInstanceList) {
    Set<UserDynamicLink> dynamicLinks = new HashSet<>();
    teamMemberInstanceList.forEach(teamMemberInstance -> {
      UserDynamicLink dynamicLink = new UserDynamicLink();
      Deal teamMemberInstanceDeal = teamMemberInstance.getDynamicDealTeam().getDeal();
      dynamicLink.setDeal(teamMemberInstanceDeal);
      dynamicLink.setEntityName(teamMemberInstanceDeal.getDealShortName());
      dynamicLink.setEntityType(AfricinvestEntityEnumType.DEAL);
      dynamicLink.setLinkScopeType(UserLinkTypeScopeEnum.DEAL_TEAM_MEMBER);
      dynamicLink.setTeamGroup(getTeamGroupFromTeamMember(teamMemberInstance.getTeamMember()));
      dynamicLink.setTeamMember(teamMemberInstance.getTeamMember());
      if (dynamicLink.getDeal() != null) {
        AIUser user = teamMemberInstance.getConcreteUser();
        if (user != null) {
          dynamicLink.setUser(teamMemberInstance.getConcreteUser());
          dynamicLinks.add(dynamicLink);
        }
      }
    });
    userDynamicLinkRepository.saveAll(dynamicLinks);
  }

  public TeamGroup getTeamGroupFromTeamMember(TeamMember teamMember) {
    TeamGroup teamGroup = teamMember.getTeamGroupList().stream().max(Comparator.comparingLong(TeamGroup::getId)).orElse(null);
    return teamGroup;
  }


}
