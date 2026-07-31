package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricParametersDto {

  private List<String> reportingFormat;

  private List<ParameterDto> quantityTypes;

  private List<ParameterDto> levels;

  public MetricParametersDto() {
    reportingFormat = new ArrayList<String>();
    quantityTypes = new ArrayList<ParameterDto>();
    levels = new ArrayList<ParameterDto>();
  }
}
