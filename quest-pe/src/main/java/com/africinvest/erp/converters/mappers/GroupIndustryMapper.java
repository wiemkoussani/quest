package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.parameter.GroupIndustry;
import com.africinvest.erp.dto.dashboard.DashboardGroupIndustryDto;
import com.africinvest.erp.dto.parameter.GroupIndustryDto;
import com.africinvest.erp.dto.parameter.IndustryDto;
import java.util.Collections;
import java.util.Comparator;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = GlobalMapperConfig.class, uses = {IndustryMapper.class, CommonMapperService.class})
public interface GroupIndustryMapper {

  static Comparator<IndustryDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };

  @Mapping(target = "name", source = "GroupIndustry", qualifiedByName = "getNameOrGenericName")
  GroupIndustryDto groupIndustryToGroupIndustryDto(GroupIndustry GroupIndustry);

  @AfterMapping
  default void groupIndustryToGroupIndustryDtoAfterMapping(
      @MappingTarget GroupIndustryDto GroupIndustryDto) {
    Collections.sort(GroupIndustryDto.getIndustries(), paramComparator);
  }

  @Mapping(target = "industries", ignore = true)
  GroupIndustry groupIndustryDtoToGroupIndustry(GroupIndustryDto GroupIndustryDto);

  @Mapping(target = "nodes", source = "industries")
  DashboardGroupIndustryDto groupIndustryToDashboardGroupIndustryDto(GroupIndustry groupIndustry);

  GroupIndustry dashboardGroupIndustryDtoToGroupIndustry(
      DashboardGroupIndustryDto dashboardGroupIndustryDto);


}
