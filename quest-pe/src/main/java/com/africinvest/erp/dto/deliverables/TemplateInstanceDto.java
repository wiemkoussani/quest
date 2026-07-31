package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.enumerations.TemplateDisplayModeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplateInstanceDto {

  private Long id;

  private String name;

  private ParameterDto category;

  private String description;

  private String representation;

  private TemplateDisplayModeEnum displayMode;
}
