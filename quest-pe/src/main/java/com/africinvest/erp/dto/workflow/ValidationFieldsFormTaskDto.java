package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.domain.workflow.ValidationFieldsFormTask;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.task.TaskDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ProcessTaskTypeEnum;
import com.africinvest.erp.service.Commons.TaskBuilder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class ValidationFieldsFormTaskDto extends TaskDto implements
    TaskBuilder<ValidationFieldsFormTask, ValidationFieldsFormTaskDto> {

  private Long validationFormTaskId;

  private String deal;

  private String process;

  private String step;

  private String form;

  private Boolean validated;

  private DealDetailsDto dealDetails;

  private CompanyDetailsDto companyDetails;

  private AIUserDto delegateUser;

  private ProcessTaskTypeEnum processType;

  private ProcessMandatoryFieldsDefinitionDto processMandatoryFieldsDefinition;

  private Date validationDate;
  private Date submissionDate;

}
