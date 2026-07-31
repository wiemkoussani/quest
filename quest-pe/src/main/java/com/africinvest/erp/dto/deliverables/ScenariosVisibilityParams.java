package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ScenariosVisibilityParams {

  private List<OrderedParameterDto> scenarios;

  private boolean isWithoutScenarioIncluded;

  public ScenariosVisibilityParams() {
    this.scenarios = new ArrayList<>();
  }
}
