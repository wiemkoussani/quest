package com.africinvest.erp.dto.deal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DynamicICApprovalDto {

  private Long id;

  private String Label;

  private Double fcyValue;

  private Double lcyValue;

  private String type;
}
