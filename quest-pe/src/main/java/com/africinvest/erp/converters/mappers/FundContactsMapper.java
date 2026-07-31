package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.dto.fund.FundContactsDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {ContactMapper.class, InvestorMapper.class,InvestorVehicleMapper.class,
    FundMapper.class})
public interface FundContactsMapper {
  @Mapping(target = "investorVehicle", source = "fundContacts.vehicle")
  FundContactsDto fundContactsToFundContactsDto(FundContacts fundContacts);

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "id", source = "id")
  @Mapping(target = "fund", source = "fund")
  @Mapping(target = "investor", source = "investor")
  @Mapping(target = "vehicle", source = "investorVehicle")
  FundContacts fundContactsDtoToFundContacts(FundContactsDto dto);

}
