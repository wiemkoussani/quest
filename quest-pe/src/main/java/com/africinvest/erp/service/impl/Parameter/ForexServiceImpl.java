package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.ForexMapper;
import com.africinvest.erp.converters.mappers.RatesMapper;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Forex;
import com.africinvest.erp.domain.parameter.Rates;
import com.africinvest.erp.dto.parameter.ForexDto;
import com.africinvest.erp.dto.parameter.RatesDto;
import com.africinvest.erp.repository.parameter.CurrencyRepository;
import com.africinvest.erp.repository.parameter.ForexRepository;
import com.africinvest.erp.repository.parameter.RatesRepository;
import com.africinvest.erp.service.Parameter.IForexService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Forex Service implementation
 */

@Service
@RequiredArgsConstructor
public class ForexServiceImpl implements IForexService {

  final ForexRepository forexRepository;

  final RatesRepository rateRepository;
  private final RatesMapper ratesMapper;
  private final ForexMapper forexMapper;
  private final CurrencyRepository currencyRepository;


  @Override
  public List<ForexDto> getAllForex() {
    List<ForexDto> list = new ArrayList<>();
    for (Forex element : forexRepository.findByActiveTrueOrderBySortRankAsc()) {
      list.add(forexMapper.forexToForexDto(element));
    }
    return list;
  }

  @Override
  public List<ForexDto> getAllForexDesc() {
    List<ForexDto> list = new ArrayList<>();
    for (Forex element : forexRepository.findByActiveTrueOrderByDateDesc()) {
      list.add(forexMapper.forexToForexDto(element));
    }
    return list;
  }

  @Override
  @Transactional
  public ForexDto saveForex(ForexDto forex) {
    Forex forexDom = forexMapper.forexDtoToForex(forex);
    forexDom = forexRepository.save(forexDom);
    Iterator<RatesDto> iterator = forex.getRates().iterator();
    Rates currentRate;
    forexDom.getRates().clear();
    while (iterator.hasNext()) {
      currentRate = ratesMapper.ratesDtoToRates(iterator.next());
      currentRate.setForex(forexDom);
      forexDom.getRates().add(currentRate);
    }
    rateRepository.saveAll(forexDom.getRates());
    return forexMapper.forexToForexDto(forexDom);
  }

  @Override
  public Map<String, Double> getRecentRates(Date calculationDate) {
    Map<String, Double> listRates = new HashMap<>();
    Forex forex = null;
    if (calculationDate != null)
      forex = forexRepository.findFirstByActiveTrueAndDateLessThanEqualOrderByDateDesc(calculationDate);

    if (forex != null) {
      List<Rates> ratesList = rateRepository.findByForexId(forex.getId());

      for (Rates rate : ratesList) {
        listRates.put(rate.getCurrency().getName(), rate.getRate());
      }
    }

    return listRates;
  }

  @Override
  public String getReferenceCurrencyName() {
    Currency referenceCurrency = currencyRepository.findByReferenceTrueAndActiveTrue();
    return referenceCurrency != null ? referenceCurrency.getName() : null;
  }

  @Override
  public ForexDto getClosestForex(Date calculationDate) {
    List<Forex> forexRates = forexRepository.findByActiveTrueOrderBySortRankAsc();
    Forex closestForex = null;
    long minDifference = Long.MAX_VALUE;
    for (Forex forex : forexRates) {
      Date forexDate = forex.getDate();
      if (forexDate != null && !forexDate.after(calculationDate)) {
        long difference = calculationDate.getTime() - forex.getDate().getTime();
        if (difference < minDifference) {
          minDifference = difference;
          closestForex = forex;
        }
      }
    }
    return forexMapper.forexToForexDto(closestForex);
  }

  @Override
  public Double findMatchingRate(List<Rates> rates, Currency baseCurrency, Currency targetCurrency) {
    if (!rates.isEmpty() && baseCurrency != null && targetCurrency != null) {
      Rates matchingRateWithTargetCurrency = rates.stream()
          .filter(rate -> rate.getCurrency().getId().equals(targetCurrency.getId())).findFirst().orElse(null);
      Rates matchingRateWithBaseCurrency = rates.stream().filter(rate -> rate.getCurrency().getId().equals(baseCurrency.getId()))
          .findFirst().orElse(null);
      if (matchingRateWithBaseCurrency != null && matchingRateWithTargetCurrency != null
          && matchingRateWithTargetCurrency.getRate() != 0.0) {
        return matchingRateWithBaseCurrency.getRate() / matchingRateWithTargetCurrency.getRate();
      }
      if (matchingRateWithBaseCurrency != null && matchingRateWithTargetCurrency != null
          && matchingRateWithTargetCurrency.getRate() == 0.0) {
        return 0.0;
      }
    }
    return null;
  }

}
