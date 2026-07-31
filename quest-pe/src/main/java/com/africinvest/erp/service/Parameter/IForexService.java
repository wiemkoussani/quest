package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Rates;
import com.africinvest.erp.dto.parameter.ForexDto;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface IForexService {

  List<ForexDto> getAllForex();

  List<ForexDto> getAllForexDesc();

  ForexDto saveForex(ForexDto forex);

  Map<String, Double> getRecentRates(Date calculationDate);

  String getReferenceCurrencyName();

  ForexDto getClosestForex(Date calculationDate);

  Double findMatchingRate(List<Rates> forexRates, Currency baseCurrency, Currency targetCurrency);
}
