package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.workflow.ValidationStepTask;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ProcessTaskTypeEnum;
import com.africinvest.erp.service.Commons.TaskBuilder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidationStepTaskDto extends TaskDto implements
    TaskBuilder<ValidationStepTask, ValidationStepTaskDto> {

  private Long validationStepTaskId;

  private String deal;

  private String process;

  private String step;

  private Boolean validated;

  private AIUserDto delegateUser;

  private ProcessTaskTypeEnum processType;

  public Long getValidationStepTaskId() {
    return validationStepTaskId;
  }

  public void setValidationStepTaskId(Long validationStepTaskId) {
    this.validationStepTaskId = validationStepTaskId;
  }

  public String getDeal() {
    return deal;
  }

  public void setDeal(String deal) {
    this.deal = deal;
  }

  public String getProcess() {
    return process;
  }

  public void setProcess(String process) {
    this.process = process;
  }

  public String getStep() {
    return step;
  }

  public void setStep(String step) {
    this.step = step;
  }

  public Boolean getValidated() {
    return validated;
  }

  public void setValidated(Boolean validated) {
    this.validated = validated;
  }

//	public Boolean getDelegated() {
//		return delegated;
//	}
//
//	public void setDelegated(Boolean delegated) {
//		this.delegated = delegated;
//	}

  public ProcessTaskTypeEnum getProcessType() {
    return processType;
  }

  public void setProcessType(ProcessTaskTypeEnum processType) {
    this.processType = processType;
  }

  public AIUserDto getDelegateUser() {
    return delegateUser;
  }

  public void setDelegateUser(AIUserDto delegateUser) {
    this.delegateUser = delegateUser;
  }

//	public Long getId() {
//		return id;
//	}
//
//	public void setId(Long id) {
//		this.id = id;
//	}
//
//	public Boolean getArchived() {
//		return archived;
//	}
//
//	public void setArchived(Boolean archived) {
//		this.archived = archived;
//	}

}
