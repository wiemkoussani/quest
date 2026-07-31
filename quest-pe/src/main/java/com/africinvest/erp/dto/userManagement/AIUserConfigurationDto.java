package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.dto.committee.CommitteeOperationDto;
import com.africinvest.erp.dto.commons.UserNotificationDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
public class AIUserConfigurationDto {

  private AIUserProfileViewDto user;

  private List<OperationDto> operations;

  private List<CommitteeOperationDto> committeeOperations;

  private Set<MetricOperationDto> metricOperations;

  private UserNotificationDto notifications;

  private Long tasksSize;

  public AIUserConfigurationDto() {
  }
}
