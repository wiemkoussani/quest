package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.domain.workflow.ValidationArtifactTask;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.task.TaskDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ProcessTaskTypeEnum;
import com.africinvest.erp.service.Commons.TaskBuilder;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidationArtifactTaskDto extends TaskDto implements
    TaskBuilder<ValidationArtifactTask, ValidationArtifactTaskDto> {

  private Long validationArtifactTaskId;

  private String deal;

  private String process;

  private String step;

  private String artifact;

  private List<DocumentDto> documentList;

  private Boolean validated;
  private AIUserDto delegateUser;

  private ProcessTaskTypeEnum processType;

  public ValidationArtifactTaskDto() {
    this.documentList = new ArrayList<>();
  }

}
