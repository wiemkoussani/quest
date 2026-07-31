package com.africinvest.erp.dto.task;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EvaluationOrRejectionTaskOpportunityDto {
  private Long taskId;
  private Long companyId;
  private Long dealId;
  private Boolean isReSend;
  private Boolean valid;
  private String comment;
}
