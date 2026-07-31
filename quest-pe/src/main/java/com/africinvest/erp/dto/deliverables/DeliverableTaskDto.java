package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.task.Task;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.task.TaskDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.CategoryEnum;
import com.africinvest.erp.enumerations.DeliverableTaskValidationTypeEnum;
import com.africinvest.erp.enumerations.PeriodEnum;
import com.africinvest.erp.service.Commons.TaskBuilder;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverableTaskDto extends TaskDto implements TaskBuilder<Task, DeliverableTaskDto> {

  private String name;

  private CategoryEnum category;

  private PeriodEnum period;

  private DeliverableTaskValidationTypeEnum validationType;

  private PeriodDto scenarioPeriod;

  private CompanyNameDto companyValidator;

  private CompanyNameDto sicarCompany;

  private List<AIUserDto> usersValidators;

  private List<CompanyNameDto> companiesValidators;

  private boolean archivedTaskForCompany;

  private long taskInstanceValidationRequestId;

  private List<TemplateDto> deliverableTemplateList = new ArrayList<>();

  public DeliverableTaskDto() {
  }

}
