package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.BehavioralConfiguration;
import com.africinvest.erp.domain.parameter.IPAddressRestrictionConfiguration;
import com.africinvest.erp.dto.configuration.BehavioralConfigurationDto;
import com.africinvest.erp.dto.configuration.IPAddressRestrictionConfigurationDto;
import org.mapstruct.Mapper;


@Mapper(config = GlobalMapperConfig.class)
public interface AccessRightConfigurationMapper {


  IPAddressRestrictionConfiguration ipAddressRestrictionConfigurationDtoToIPAddressRestrictionConfiguration(
      IPAddressRestrictionConfigurationDto configDto);


  IPAddressRestrictionConfigurationDto ipAddressRestrictionConfigurationToIPAddressRestrictionConfigurationDto(
      IPAddressRestrictionConfiguration config);


  BehavioralConfiguration behavioralConfigurationDtoToBehavioralConfiguration(
      BehavioralConfigurationDto configdto);


  BehavioralConfigurationDto behavioralConfigurationToBehavioralConfigurationDto(
      BehavioralConfiguration config);
}
