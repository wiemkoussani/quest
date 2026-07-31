package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.dto.parameter.CountryDto;
import com.africinvest.erp.dto.parameter.GovernorateDto;
import com.africinvest.erp.views.CountryView;
import java.util.Collections;
import java.util.Comparator;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = GlobalMapperConfig.class, uses = {GovernorateMapper.class, CommonMapperService.class})
public interface CountryMapper {

  static Comparator<GovernorateDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };

  @Mapping(target = "name", source = "country", qualifiedByName = "getNameOrGenericName")
  CountryDto countryToCountryDto(Country country);

  @Mapping(target = "governorates", ignore = true)
  Country countryDtoToCountry(CountryDto countryDto);

  @AfterMapping
  default void countryToCountryDtoAfterMapping(
      @MappingTarget CountryDto countryDto) {
    Collections.sort(countryDto.getGovernorates(), paramComparator);
  }

  Country countryViewToCountry(CountryView countryView);
}
