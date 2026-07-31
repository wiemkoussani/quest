package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.fund.DynamicFundTeamDto;
import com.africinvest.erp.dto.team.TeamDefinitionDto;
import com.africinvest.erp.dto.team.TeamGroupDto;

import java.util.List;

public interface IFundTeamService {

  void saveTeamDefinition(List<TeamGroupDto> teamGroupsDto);

  TeamDefinitionDto getLastTeamDefinition();


    DynamicFundTeamDto updateDynamicFundTeam(DynamicFundTeamDto dynamicFundTeamDto);

  DynamicFundTeamDto getDynamicFundTeam(Long fundId, Integer revisionId);
}
