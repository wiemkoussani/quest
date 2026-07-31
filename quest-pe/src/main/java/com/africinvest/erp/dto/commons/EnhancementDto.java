package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EnhancementDto {

  private String description;

  private Long id;

  private ParameterDto type;

  private Integer year;

}
