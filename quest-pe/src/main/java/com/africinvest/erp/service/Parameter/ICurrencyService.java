package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.CurrencyConfigDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import java.util.List;

public interface ICurrencyService {

  List<CurrencyDto> getAllCurrencies();

  CurrencyConfigDto getCurrencyConfiguration();

}
