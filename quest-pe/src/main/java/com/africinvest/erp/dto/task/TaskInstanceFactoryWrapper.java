package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.task.DeliverableTaskDispatch;
import com.africinvest.erp.enumerations.DeliverableTaskValidationTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskInstanceFactoryWrapper {

  private DeliverableTaskDispatch taskDispatch;

  private Company companyValidator;
  private Company sicar;

  private DeliverableTaskValidationTypeEnum validationType;

  public TaskInstanceFactoryWrapper(DeliverableTaskDispatch taskDispatch, Company companyValidator, Company sicar,
                                    DeliverableTaskValidationTypeEnum validationType) {
    this.taskDispatch = taskDispatch;
    this.companyValidator = companyValidator;
    this.validationType = validationType;
    this.sicar = sicar;
  }
}
