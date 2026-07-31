package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.workflow.DynamicValidationRequest;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.dto.workflow.DynamicStatusModificationRequestDto;
import com.africinvest.erp.dto.workflow.StatusDto;
import com.africinvest.erp.dto.workflow.WorkflowInstanceDto;
import com.africinvest.erp.service.Commons.TaskBuilder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DynamicValidationRequestDto extends TaskDto implements
    TaskBuilder<DynamicValidationRequest, DynamicValidationRequestDto> {

  private boolean hasMoreInformationRequest;

  private StatusDto requestedStatus;

  private DynamicStatusModificationRequestDto dynamicStatusModificationRequest;

  private WorkflowInstanceDto workflowInstance; // equivalent of process attribute in ValidationRequest class

  private AIUserDto validator;

  private Boolean validated;

  private String rejectionMessage;

  private String dealName;

}
