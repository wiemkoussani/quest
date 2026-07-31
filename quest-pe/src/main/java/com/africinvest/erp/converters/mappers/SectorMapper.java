package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.dto.dashboard.DashboardSectorDto;
import com.africinvest.erp.dto.parameter.GroupIndustryDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import java.util.Collections;
import java.util.Comparator;
import org.mapstruct.*;

@Mapper(config = GlobalMapperConfig.class, uses = {GroupIndustryMapper.class, CommonMapperService.class})
public interface SectorMapper {

  static Comparator<GroupIndustryDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };

  @Mapping(target = "name", source = "sector", qualifiedByName = "getNameOrGenericName")
  SectorDto sectorToSectorDto(Sector sector);

  @AfterMapping
  default void sectorToSectorDtoAfterMapping(@MappingTarget SectorDto sectorDto) {
    Collections.sort(sectorDto.getGroupIdustries(), paramComparator);
  }


  @Mapping(target = "groupIdustries", ignore = true)
  @Mapping(target = "name", source = "sectorDto", qualifiedByName = "getNameFromSectorDto")
  Sector sectorDtoToSector(SectorDto sectorDto);

  @Mapping(target = "nodes", source = "groupIdustries")
  DashboardSectorDto sectorToDashboardSectorDto(Sector sector);

  Sector dashboardSectorDtoToSector(DashboardSectorDto dashboardSectorDto);

  @Named("getNameFromSectorDto")
  default String getNameFromSectorDto(SectorDto sectorDto) {
    return sectorDto.getName() != null ? sectorDto.getName() : sectorDto.getValue();
  }


}
