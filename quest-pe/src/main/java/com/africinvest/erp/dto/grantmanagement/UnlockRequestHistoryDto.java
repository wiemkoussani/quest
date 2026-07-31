package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.UnlockRequestStatusEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class UnlockRequestHistoryDto {
  private Long id;
  private UnlockRequestStatusEnum status;
  private Long launchDate;
  private Long validationOrRejectionDate;
  private GrantStatusEnum requestedStatus;
  private List<GrantProcessStepDto> steps = new ArrayList<>();
  private GrantTypeEnum relatedGrantBenefitName;
}
