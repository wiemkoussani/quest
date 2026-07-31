package com.africinvest.erp.dto.esg;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class APSItemDto {

  private Boolean picked = false;
  private String risk;
  private String opportunity;
}
