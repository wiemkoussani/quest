package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.parameter.OtherGovernorate;
import com.africinvest.erp.dto.parameter.OtherGovernorateDto;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", disableSubMappingMethodsGeneration = true, uses = {DelegationMapper.class, CommonMapperService.class})
public interface OtherGovernorateMapper {

  @Mapping(target = "name", source = "otherGovernorate", qualifiedByName = "getNameOrGenericName")
  OtherGovernorateDto otherGovernorateToOtherGovernorateDto(OtherGovernorate otherGovernorate);

  OtherGovernorate otherGovernorateDtoToOtherGovernorate(OtherGovernorateDto otherGovernorate);

  List<OtherGovernorateDto> otherGovernorateListToOtherGovernorateDtoList(List<OtherGovernorate> otherGovernorates);

}
