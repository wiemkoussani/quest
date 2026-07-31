package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.parameter.CurrencyConfigDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.ForexDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CurrencyTreeDto {

  private ArrayList<CurrencyDto> currencies;

  private CurrencyConfigDto currencyConfig;

  private ArrayList<ForexDto> forex;

}
