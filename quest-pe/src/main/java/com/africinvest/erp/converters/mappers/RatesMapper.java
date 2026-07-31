package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.Rates;
import com.africinvest.erp.dto.parameter.RatesDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CurrencyMapper.class})
public interface RatesMapper {

  RatesDto ratesToRatesDto(Rates rates);

  Rates ratesDtoToRates(RatesDto ratesDto);


  List<Rates> ratesDtoListToRatesList(List<RatesDto> ratesDto);
}
