package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamDefinition;
import com.africinvest.erp.dto.deal.DealTeamParametersDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.TeamDefinitionMembershipEnum;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.TeamDefinitionRepository;
import com.africinvest.erp.service.Parameter.IFundTeamParameterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FundTeamParameterServiceImpl implements IFundTeamParameterService {

  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final AIUserRepository userRepository;
  private final AIUserMapper aiUserMapper;
  private final FundRepository fundRepository;
  private final TeamDefinitionRepository teamDefinitionRepository;


  @Override
  public DealTeamParametersDto getFundTeamParameters(Long fundId) {
    DealTeamParametersDto dealTeamParameter = new DealTeamParametersDto();
    List<AIUser> allActiveUsers = userRepository.findAllActive();
    List<AIUserDto> users = new ArrayList<>();
    for (AIUser user : allActiveUsers) {
      users.add(aiUserMapper.aiUsertoAIUserDto(user));
    }
    Fund fund = fundRepository.findById(fundId).orElse(null);
    TeamDefinition teamDefinition = null;
    if (fund.getDynamicTeam() != null) {
      teamDefinition = fund.getDynamicTeam().getTeamDefinition();
    } else {
      teamDefinition = teamDefinitionRepository
          .findFirst1ByRelatedToOrderByCreationDateDesc(TeamDefinitionMembershipEnum.FUND);
    }
    if (teamDefinition != null) {
      dealTeamParameter.setTeamGroupList(
          workflowDefinitionMapper.teamGroupListToTeamGroupDtoList(
              teamDefinition.getTeamGroupList()));
    }
    dealTeamParameter.setAiUsers(users);
    return dealTeamParameter;
  }
}
