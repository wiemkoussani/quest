package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.parameter.Industry;
import com.africinvest.erp.dto.dashboard.DashboardIndustryDto;
import com.africinvest.erp.dto.parameter.IndustryDto;
import com.africinvest.erp.dto.parameter.SubIndustryDto;
import java.util.Collections;
import java.util.Comparator;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = GlobalMapperConfig.class, uses = {SubIndustryMapper.class, CommonMapperService.class})
public interface IndustryMapper {

  static Comparator<SubIndustryDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };

  @Mapping(target = "name", source = "industry", qualifiedByName = "getNameOrGenericName")
  IndustryDto industryToIndustryDto(Industry industry);

  @AfterMapping
  default void industryToIndustryDtoAfterMapping(@MappingTarget IndustryDto industryDto) {
    Collections.sort(industryDto.getSubIdustries(), paramComparator);
  }

  @Mapping(target = "subIdustries", ignore = true)
  Industry industryDtoToIndustry(IndustryDto industryDto);


  @Mapping(target = "nodes", source = "subIdustries")
  DashboardIndustryDto industryToDashboardIndustryDto(Industry industry);

  Industry dashboardIndustryDtoToIndustry(DashboardIndustryDto dashboardIndustryDto);


}
