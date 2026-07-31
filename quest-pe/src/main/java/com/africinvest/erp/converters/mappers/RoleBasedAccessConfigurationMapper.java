package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.dto.configuration.AuthorizedUsersByOperationDto;
import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class, RoleMapper.class})
public interface RoleBasedAccessConfigurationMapper {

  @Mapping(target = "whiteListUsers", ignore = true)
  @Mapping(target = "blackListUsers", ignore = true)
  RoleBasedAccessConfiguration authorizedUsersByOperationDtoToRoleBasedAccessConfiguration(AuthorizedUsersByOperationDto authorizedUsersByOperationDto);

  @Mapping(target = "authorizedRoles", source = "roles")
  AuthorizedUsersByOperationDto roleBasedAccessConfigurationToAuthorizedUsersByOperationDto(RoleBasedAccessConfiguration roleBasedAccessConfiguration);

  @Mapping(target = "selectedRoles", source = "roles")
  @Mapping(target = "configurationByOperation", source = "roleBasedAccessConfiguration")
  @Mapping(target = "confidential", source = "dynamicRoleBasedAccessConfiguration", qualifiedByName = "getConfidential")
  DynamicRoleBasedAccessConfigurationDto dynamicRoleBasedAccessConfigurationToDynamicRoleBasedAccessConfigurationDto(DynamicRoleBasedAccessConfiguration dynamicRoleBasedAccessConfiguration);

  @Named("getConfidential")
  default boolean getConfidential(DynamicRoleBasedAccessConfiguration config) {
    if (config.getRelatedTo() != null) {
      return (config.getRelatedTo() instanceof Company company) ? company.isConfidential()
          : config.getRelatedTo() instanceof Investor investor && investor.isConfidential();
    } else if (config.getRelatedDeal() != null) {
      return config.getRelatedDeal().getConfidential();
    } else {
      return false;
    }
  }

  @Mapping(target = "roles", source = "selectedRoles")
  DynamicRoleBasedAccessConfiguration dynamicRoleBasedAccessConfigurationDtoToDynamicRoleBasedAccessConfiguration(DynamicRoleBasedAccessConfigurationDto dynamicRoleBasedAccessConfigurationDto);
}
