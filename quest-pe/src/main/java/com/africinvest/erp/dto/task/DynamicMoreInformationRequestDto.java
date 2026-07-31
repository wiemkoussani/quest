package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.workflow.DynamicMoreInformationRequest;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.service.Commons.TaskBuilder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DynamicMoreInformationRequestDto extends TaskDto implements
    TaskBuilder<DynamicMoreInformationRequest, DynamicMoreInformationRequestDto> {

  private String answer;
  private boolean currentMoreInformationRequest = true;
  private AIUserDto concerned;
  private String requestText;
  private DynamicValidationRequestDto dynamicValidationRequest;

}
