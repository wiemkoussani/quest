package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.enumerations.ParameterCategoryEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DefaultParameterConfigurationDto {

  private Long id;

  private ParameterTypeEnum parameterType;

  private ParameterCategoryEnum category;

  private Long parameterId;

  public DefaultParameterConfigurationDto() {
  }
}
