package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.enumerations.ParameterSectionEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OtherParameterDto {

  private Long id;

  private String value;

  private boolean active = true;

  private Integer sortRank;

  private ParameterSectionEnum section;

  public OtherParameterDto() {
  }
}
