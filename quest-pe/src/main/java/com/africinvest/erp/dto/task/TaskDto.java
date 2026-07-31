package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskDto {

  private Long id;

  private String subject;

  private Date creationDate;

  private AIUserDto createdBy;

  private Date deadlineDate;

  private boolean archived;

  private SpecificTaskTypeEnum type;

  private boolean delegated;

  private List<TaskRelatedEntityDto> relatedTo;


  public TaskDto() {
  }
}
