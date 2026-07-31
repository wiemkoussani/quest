package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransitionMandatoryFieldsDto {

  private Long id;
  private Set<MandatoryFieldsEnum> mandatoryFields;
  private List<Long> dynamicICApprovalMandatoryFields;
  private List<Long> dynamicSubICApprovalMandatoryFields;
  private List<Long> dynamicDealMainTermMandatoryFields;
  private List<Long> dynamicCompanyKeyDatesMandatoryFields;
}
