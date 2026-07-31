package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.domain.parameter.SubRegion;
import com.africinvest.erp.dto.parameter.CountryDto;
import com.africinvest.erp.dto.parameter.SubRegionDto;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.africinvest.erp.dto.parameter.SubRegionModelDTO;
import org.mapstruct.*;

@Mapper(config = GlobalMapperConfig.class, uses = {CountryMapper.class, CommonMapperService.class})
public interface SubRegionMapper {

  static Comparator<CountryDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };

  @Mapping(target = "name", source = "subRegion", qualifiedByName = "getNameOrGenericName")
  SubRegionDto subRegionToSubRegionDto(SubRegion subRegion);

  @AfterMapping
  default void subRegionToSubRegionDtoAfterMapping(@MappingTarget SubRegionDto subRegionDto) {
    Collections.sort(subRegionDto.getCountries(), paramComparator);
  }

  @Mapping(target = "countries", ignore = true)
  SubRegion subRegionDtoToSubRegion(SubRegionDto subRegionDto);

  @Mapping(target = "countries", ignore = true)
  void updateSubRegionFromDto(SubRegionDto subRegionDto, @MappingTarget SubRegion subRegion);

  @Named("mapCountriesToNames")
  default List<String> mapCountriesToNames(List<Country> countries) {
    if (countries == null) return List.of();
    return countries.stream()
            .map(Country::getName)
            .sorted()
            .collect(Collectors.toList());
  }

  @Mapping(target = "countries", source = "countries", qualifiedByName = "mapCountriesToNames")
  SubRegionModelDTO subRegionToSubRegionModelDTO(SubRegion subRegion);




}
