package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.parameter.Governorate;
import com.africinvest.erp.dto.parameter.DelegationDto;
import com.africinvest.erp.dto.parameter.GovernorateDto;
import java.util.Collections;
import java.util.Comparator;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = GlobalMapperConfig.class, uses = {DelegationMapper.class, CommonMapperService.class})

public interface GovernorateMapper {

  static Comparator<DelegationDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };

  @Mapping(target = "name", source = "governorate", qualifiedByName = "getNameOrGenericName")
  GovernorateDto GovernorateToGovernorateDto(Governorate governorate);

  @AfterMapping
  default void GovernorateToGovernorateDtoAfterMapping(
      @MappingTarget GovernorateDto governorateDto) {
    Collections.sort(governorateDto.getDelegations(), paramComparator);
  }

  @Mapping(target = "delegations", ignore = true)
  Governorate GovernorateDtoToGovernorate(GovernorateDto governorateDto);


}
