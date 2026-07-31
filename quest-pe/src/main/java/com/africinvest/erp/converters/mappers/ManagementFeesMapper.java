package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.fund.ManagementFeesConfigurationPerYear;
import com.africinvest.erp.dto.fund.ManagementFeesConfigurationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {InvestorMapper.class})

public interface ManagementFeesMapper {


  ManagementFeesConfigurationPerYear managementFeesConfigurationDtoToManagementFeesConfigurationPerYear(
      ManagementFeesConfigurationDto managementFeesConfigurationDto);


  ManagementFeesConfigurationDto managementFeesConfigurationPerYearToManagementFeesConfigurationDto(
      ManagementFeesConfigurationPerYear managementFeesConfigurationPerYear);
}
