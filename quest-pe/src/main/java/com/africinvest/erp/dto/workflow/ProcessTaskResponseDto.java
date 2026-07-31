package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.team.TeamMemberInstanceDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessTaskResponseDto {

  TeamMemberInstanceDto user;

  Boolean validResponse;
}
