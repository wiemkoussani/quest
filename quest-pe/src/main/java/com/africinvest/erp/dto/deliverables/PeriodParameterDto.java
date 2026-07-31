package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PeriodParameterDto {

  private List<String> periodTypes;
  private List<String> months;
  private List<OrderedParameterDto> scenarios;
  private List<String> datePeriods;
}
