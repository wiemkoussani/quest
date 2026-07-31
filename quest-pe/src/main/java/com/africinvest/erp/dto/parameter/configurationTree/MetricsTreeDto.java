package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.dto.parameter.UnitDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MetricsTreeDto {

  private ArrayList<UnitDto> units;

  private ArrayList<OrderedParameterDto> scenarios;

  private ArrayList<ParameterDto> categories;

  private ArrayList<ParameterDto> metricQuantityTypes;

  private ArrayList<ParameterDto> metricLevels;
}
