package com.africinvest.erp.dto.accessRights;

import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ModuleDto {

  private Long id;
  private AccessRightsModuleEnum name;
  private PrivilegeDto ownerPrivilege;
  private PrivilegeDto fundTeamPrivilege;
  private PrivilegeDto dealTeamPrivilege;
  private PrivilegeDto publicPrivilege;
  private Set<String> subModuleSet;
}