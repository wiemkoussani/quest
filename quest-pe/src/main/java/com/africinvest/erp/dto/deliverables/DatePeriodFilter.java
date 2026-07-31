package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.enumerations.PeriodDateTypeEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DatePeriodFilter {

  private DatePeriodInterval interval;
  private List<PeriodDateTypeEnum> selectedPeriodType;
  private List<OrderedParameterDto> selectedScenarios;

  public DatePeriodFilter() {
    this.selectedPeriodType = new ArrayList<>();
    this.selectedScenarios = new ArrayList<>();
  }
}
