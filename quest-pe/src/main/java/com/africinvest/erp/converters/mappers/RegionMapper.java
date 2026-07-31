package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.parameter.Region;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.RegionModelDTO;
import com.africinvest.erp.dto.parameter.SubRegionDto;
import java.util.Collections;
import java.util.Comparator;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {SubRegionMapper.class, CommonMapperService.class})
public interface RegionMapper {

  static Comparator<SubRegionDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };

  @Mapping(target = "name", source = "region", qualifiedByName = "getNameOrGenericName")
  RegionDto regionToRegionDto(Region region);

  @AfterMapping
  default void regionToRegionDtoAfterMapping(RegionDto regionDto) {
    Collections.sort(regionDto.getSubRegions(), paramComparator);
  }

  @Mapping(target = "subRegions", ignore = true)
  Region regionDtoToRegion(RegionDto regionDto);

  RegionModelDTO regionToRegionModelDTO(Region region);


}
