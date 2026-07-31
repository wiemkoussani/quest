package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.parameter.Delegation;
import com.africinvest.erp.dto.parameter.DelegationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class})
public interface DelegationMapper {

  @Mapping(target = "name", source = "delegation", qualifiedByName = "getNameOrGenericName")
  DelegationDto delegationToDelegationDto(Delegation delegation);

  Delegation delegationDtoToDelegation(DelegationDto delegationDto);

}
