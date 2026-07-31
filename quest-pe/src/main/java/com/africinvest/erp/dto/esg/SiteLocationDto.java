package com.africinvest.erp.dto.esg;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SiteLocationDto {

  private Long id;

  private String siteLocation;

  private Double kmFromCapital;

  private ParameterDto siteCategory;
}
