package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.team.OtherTeamDto;

import java.util.List;

public interface IOtherTeamService {

  public List<OtherTeamDto> getTeams();

  public OtherTeamDto saveTeam(OtherTeamDto team);

  public Boolean validateOtherTeamEmail(String email);

  void deleteTeam(Long id);

}
