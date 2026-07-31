package com.africinvest.erp.dto.committee;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FollowUpFilter {

  private Long committeeId;
  private Long fundId;
  private Long dealId;

  private Long companyId;

}
