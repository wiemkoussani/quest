package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.DeliverableTaskValidationTypeEnum;
import com.africinvest.erp.enumerations.ProcessTaskTypeEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskTypeEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DelegationTaskDto {

  private Long id;

  private AIUserDto sender;

  private AIUserDto delegate;

  private Date creationDate;

  private TaskTypeEnum tasktype;

  private Long taskId;

  private String description;

  private DeliverableTaskValidationTypeEnum validationType;

  private ProcessTaskTypeEnum processType;

  private SpecificTaskTypeEnum specificType;

  public DelegationTaskDto() {
  }
}
