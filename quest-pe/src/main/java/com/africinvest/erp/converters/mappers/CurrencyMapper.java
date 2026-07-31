package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.CurrencyModelDTO;
import com.africinvest.erp.views.CurrencyView;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, componentModel = "spring")

public interface CurrencyMapper {


  CurrencyDto currencyToCurrencyDto(Currency currency);


  Currency currencyDtoToCurrency(CurrencyDto dto);

  Currency currencyViewToCurrency(CurrencyView currencyView);

  Currency CurrencyModelDTOToCurrency(CurrencyModelDTO currencyModelDTO);
  CurrencyModelDTO currencyToCurrencyModelDTO(Currency currency);


}
