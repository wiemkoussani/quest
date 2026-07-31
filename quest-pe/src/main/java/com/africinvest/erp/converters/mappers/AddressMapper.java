package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.views.DealView.AddressView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(config = GlobalMapperConfig.class, uses = {LocationMapper.class, ParameterMapper.class, InvestorMapper.class,
    OtherGovernorateMapper.class,
    CountryMapper.class,
    DelegationMapper.class})
public interface AddressMapper {


  @Mapping(target = "contact", ignore = true)
  @Mapping(target = "zipCode", ignore = true)
  AddressDto addressToAddressDto(Address address);


  @Mapping(target = "contact", ignore = true)
  @Mapping(target = "zipCode", ignore = true)
  Address addressDtoToAddress(AddressDto addressDto);

  Address AddressViewToAddress(AddressView addressView);
}
