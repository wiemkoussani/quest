package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.userManagement.RoleDto;
import com.africinvest.erp.enumerations.RoleTypeEnum;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.stream.Collectors;

@Mapper(config = GlobalMapperConfig.class, uses = {CommitteeOperationMapper.class,
    AIUserMapper.class, OperationMapper.class, MetricOperationMapper.class})
public abstract class RoleMapper {

  @Autowired
  protected DealOverviewMapper dealOverviewMapper;
  @Autowired
  protected FundMapper fundMapper;
  @Autowired
  protected DealCompanyParametersMapper dealCompanyParametersMapper;
  @Autowired
  protected ParameterMapper parameterMapper;

  @Mapping(target = "roleDto", source = "role")
  @Mapping(target = "emailBlackList", source = "emailBlacklist", qualifiedByName = "aiUserToSimpleAIUserDto")
  @Mapping(target = "phoneBlackList", source = "phoneBlacklist", qualifiedByName = "aiUserToSimpleAIUserDto")
  @Mapping(target = "documentBlackList", source = "documentBlacklist", qualifiedByName = "aiUserToSimpleAIUserDto")
  @Mapping(target = "disabled", ignore = true)
  @Mapping(target = "funds", ignore = true)
  @Mapping(target = "offices", ignore = true)
  @Mapping(target = "staticRoles", ignore = true)
  @Mapping(target = "deals", ignore = true)
  @Mapping(target = "positions", ignore = true)
  public abstract RoleDto roleToRoleDto(Role role);

  @AfterMapping
  public void dynamicRoleToRoleDto(@MappingTarget RoleDto roleDto, Role role) {
    if ((role.getRoleType()).equals(RoleTypeEnum.DYNAMIC)) {
      roleDto.setFunds(role.getFunds().stream().map(fund -> fundMapper.fundToFundNameDto(fund))
          .collect(Collectors.toList()));
      roleDto.setOffices(role.getOffices().stream()
          .map(office -> dealCompanyParametersMapper.officeToOfficeDto(office))
          .collect(Collectors.toList()));
      roleDto.setStaticRoles(
          role.getRoles().stream().map(this::roleToRoleDto)
              .collect(Collectors.toList()));
      roleDto.setDeals(
          role.getDeals().stream().map(deal -> dealOverviewMapper.dealToDealNameDto(deal))
              .collect(Collectors.toList()));
      roleDto.setPositions(
          role.getPositions().stream()
              .map(position -> parameterMapper.parameterToParameterDto(position))
              .collect(Collectors.toList()));
    }
  }


  @Mapping(target = "role", source = "roleDto")
  @Mapping(target = "operations", ignore = true)
  @Mapping(target = "committeeOperations", ignore = true)
  @Mapping(target = "emailBlacklist", ignore = true)
  @Mapping(target = "phoneBlacklist", ignore = true)
  @Mapping(target = "documentBlacklist", ignore = true)
  @Mapping(target = "offices", ignore = true)
  @Mapping(target = "funds", ignore = true)
  @Mapping(target = "deals", ignore = true)
  @Mapping(target = "positions", ignore = true)
  @Mapping(target = "metricOperations", ignore = true)
  @Mapping(target = "disabled", ignore = true)
  public abstract Role roleDtoToRole(RoleDto roleDto);

}
