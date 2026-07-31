package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.UnitDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplateDecimalParameters {

  private List<CurrencyDto> currencies;

  private List<UnitDto> units;
}
