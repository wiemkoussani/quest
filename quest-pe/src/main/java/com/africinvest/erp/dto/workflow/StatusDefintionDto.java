package com.africinvest.erp.dto.workflow;

import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatusDefintionDto {

  private StatusDto coInvForkStatus;

  private List<StatusDto> statusList;

  private List<StatusDto> cashflowStatusList;

  private Map<Long, String> statusReplacementMap;

  public StatusDefintionDto() {
  }

  public StatusDefintionDto(StatusDto coInvForkStatus, List<StatusDto> statusList,
      List<StatusDto> cashflowStatusList) {
    this.coInvForkStatus = coInvForkStatus;
    this.statusList = statusList;
    this.cashflowStatusList = cashflowStatusList;
  }
}
