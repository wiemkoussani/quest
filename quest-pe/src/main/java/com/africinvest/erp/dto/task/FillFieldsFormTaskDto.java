package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.workflow.FillFieldsFormTask;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.ProcessTaskTypeEnum;
import com.africinvest.erp.service.Commons.TaskBuilder;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FillFieldsFormTaskDto extends TaskDto implements
    TaskBuilder<FillFieldsFormTask, FillFieldsFormTaskDto> {

  private Long fillFieldsFormStepTaskId;

  private String deal;

  private String process;

  private String step;

  private List<MandatoryFieldsEnum> missingMandatoryFields;
  private List<Long> icApprovalInstrumentTypeDtos;
  private List<Long> subICApprovalInstrumentTypeDtos;

  private List<Long> dynamicDealMainTermDto;

  private List<Long> dynamicCompanyKeyDateDto;
  private Boolean validated;
  private AIUserDto delegateUser;
  private ProcessTaskTypeEnum processType;
  private List<Long> customKeyFigureFields;
  private List<Long> customValuationAtEntryFields;
  private List<Long> customOtherDealInfoFields;
  private List<Long> customDealOverviewFields;

  public Boolean getValidated() {
    return validated;
  }

  public void setValidated(Boolean validated) {
    this.validated = validated;
  }

}
