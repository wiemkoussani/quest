package com.africinvest.erp.service.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.GrantTeamDto;

public interface IGrantTeamService {

  GrantTeamDto saveGrantTeam(GrantTeamDto grantTeamDto);

  GrantTeamDto getTeamByGrantId(Long grantId);
}
