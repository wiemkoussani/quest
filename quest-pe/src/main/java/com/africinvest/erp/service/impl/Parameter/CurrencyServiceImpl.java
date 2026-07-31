package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.CurrencyMapper;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.dto.parameter.CurrencyConfigDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.repository.parameter.CurrencyRepository;
import com.africinvest.erp.service.Parameter.ICurrencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Currency service implementation
 */

@Service
@RequiredArgsConstructor
public class CurrencyServiceImpl implements ICurrencyService {

  final CurrencyRepository currencyRepo;
  private final CurrencyMapper currencyMapper;


  @Override
  public List<CurrencyDto> getAllCurrencies() {
    List<CurrencyDto> list = new ArrayList<>();
    for (Currency element : currencyRepo.findByActiveTrueOrderBySortRankAsc()) {
      list.add(currencyMapper.currencyToCurrencyDto(element));
    }
    return list;
  }

  @Override
  public CurrencyConfigDto getCurrencyConfiguration() {
    CurrencyConfigDto currencyConfig = new CurrencyConfigDto();
    Currency referenceCurrency = currencyRepo.findByReferenceTrueAndActiveTrue();
    if (referenceCurrency != null) {
      currencyConfig.setReferenceCurrency(currencyMapper.currencyToCurrencyDto(referenceCurrency));
    }
    Currency defaultCurrency = currencyRepo.findByDefaultCurrencyTrueAndActiveTrue();
    if (defaultCurrency != null) {
      currencyConfig.setDefaultCurrency(currencyMapper.currencyToCurrencyDto(defaultCurrency));
    }
    return currencyConfig;
  }


}
