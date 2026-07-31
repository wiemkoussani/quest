package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubIcApprovalDto {

  private Long id;

  private ParameterDto subInstrumentType;

  private Double lcyValue;

  private Double fcyValue;

  private ICApprovalInstrumentTypeDto icApprovalInstrumentType;

  public SubIcApprovalDto() {
  }
}
