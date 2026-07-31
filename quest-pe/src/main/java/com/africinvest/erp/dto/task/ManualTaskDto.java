package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.task.ManualTask;
import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.followUp.FollowUpDto;
import com.africinvest.erp.dto.fund.FundDocumentAccessConfigDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.service.Commons.TaskBuilder;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ManualTaskDto extends TaskDto implements TaskBuilder<ManualTask, ManualTaskDto> {

  private String description;

  private TaskStatusEnum status;

  private List<AIUserDto> assignees;

  private List<DocumentDto> documents;

  private DynamicRoleBasedAccessConfigurationDto relatedAccessRightConfiguration;

  private DynamicRoleBasedAccessConfigurationDto currentAccessRightConfiguration;

  private FundDocumentAccessConfigDto fundDocumentAccessConfigDto;

  private FollowUpDto followUp;

  public ManualTaskDto() {
    this.assignees = new ArrayList<AIUserDto>();
    this.documents = new ArrayList<DocumentDto>();
  }

  public ManualTaskDto(String subject, AIUserDto createdBy, String description,
      List<AIUserDto> assignees) {
    this.setSubject(subject);
    this.setCreatedBy(createdBy);
    this.description = description;
    this.setAssignees(assignees);
    this.documents = new ArrayList<DocumentDto>();
  }

}
