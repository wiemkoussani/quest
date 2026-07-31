package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeSummaryDto {

  private Long id;

  private ParameterDto committeeType;

  public CommitteeSummaryDto() {
  }
}
