package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.dto.userManagement.*;
import com.africinvest.erp.exception.RoleNotFoundException;
import java.util.List;

public interface IRoleService {

  public List<RoleDto> getRoles(String roleType);

  public List<AIUserRoleViewDto> getUserRole();

  public boolean updateUserRoles(List<AIUserRoleViewDto> userRoleList);

  public List<RoleDto> getStaticRolesDto();

  public RoleDto saveRole(RoleDto roleDto);

  /*
   * Service for Role List
   */
  public RoleDto getRole(Long id) throws RoleNotFoundException;

  public void disableRole(List<RoleDto> rolesToDisable) throws RoleNotFoundException;

  public boolean validateRoleName(String roleName);

  public List<OperationDto> getCurrentRoles();

  public RoleParametersDto getRoleParameters();

  public UserParametersDto getUserParameters();

  void deleteGeneratedRole(Long roleId);

}
