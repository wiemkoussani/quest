package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.domain.commons.AlertAssignee;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.enumerations.AssigneeTypeEnum;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.DynamicDealTeamRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AlertAssigneeService {

  private final DealRepository dealRepository;

  private final DynamicDealTeamRepository dynamicDealTeamRepository;

  private final FundRepository fundRepository;

  private final AIUserRepository aiuserRepository;


  public List<AIUser> toAIUser(AlertAssignee assignee) {
    Set<AIUser> result = new TreeSet<>(
        (user1, user2) -> (int) (user1.getId() - user2.getId()));
    if (assignee.getType().equals(AssigneeTypeEnum.DEAL_TEAM)) {
      Deal deal = dealRepository.findById(assignee.getDeal().getId()).orElse(null);
      DynamicDealTeam dealTeam = dynamicDealTeamRepository.findByDealId(deal.getId());
      result.addAll(dealTeam.getTeamMembers().stream()
          .map(TeamMemberInstance::getConcreteUser).collect(Collectors.toList()));
      result.addAll(deal.getDealOwners());
    } else if (assignee.getType().equals(AssigneeTypeEnum.FUND_TEAM)) {
      Fund fund = fundRepository.findById(assignee.getAssignee().getId()).orElse(null);
      result.addAll(fund.getDynamicTeam().getTeamMembers().stream()
          .map(TeamMemberInstance::getConcreteUser).collect(Collectors.toList()));
      result.addAll(fund.getFundOwners());
    } else if (assignee.getType().equals(AssigneeTypeEnum.USER)) {
      AIUser user = aiuserRepository.findById(assignee.getAssignee().getId()).orElse(null);
      result.add(user);
    }
    return result.stream().toList();

  }

  public List<AIUser> toAIUser(Collection<AlertAssignee> alertAssignee) {
    return alertAssignee.stream().map(this::toAIUser).flatMap(List::stream)
        .collect(Collectors.toList());
  }

}
