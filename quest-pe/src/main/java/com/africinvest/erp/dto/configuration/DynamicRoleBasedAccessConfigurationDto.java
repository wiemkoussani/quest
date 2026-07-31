package com.africinvest.erp.dto.configuration;

import com.africinvest.erp.dto.userManagement.RoleDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DynamicRoleBasedAccessConfigurationDto {

  private Long id;

  private List<RoleDto> selectedRoles;

  private List<AuthorizedUsersByOperationDto> configurationByOperation;

  private RoleDto generatedRole;

  private boolean confidential;

  public DynamicRoleBasedAccessConfigurationDto() {
    this.selectedRoles = new ArrayList<RoleDto>();
    this.configurationByOperation = new ArrayList<AuthorizedUsersByOperationDto>();
  }
}
