package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.Forex;
import com.africinvest.erp.dto.parameter.ForexDto;
import com.africinvest.erp.dto.parameter.RatesDto;
import java.util.Collections;
import java.util.Comparator;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = GlobalMapperConfig.class, uses = {RatesMapper.class, CurrencyMapper.class})
public interface ForexMapper {

  static Comparator<RatesDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };

  ForexDto forexToForexDto(Forex forex);

  @AfterMapping
  default void forexToForexDtoAfterMapping(@MappingTarget ForexDto forexDto) {
    Collections.sort(forexDto.getRates(), paramComparator);
  }


  @Mapping(target = "rates", ignore = true)
  Forex forexDtoToForex(ForexDto forexDto);

}
