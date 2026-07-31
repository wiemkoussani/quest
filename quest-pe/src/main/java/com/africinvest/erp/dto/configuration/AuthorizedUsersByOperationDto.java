package com.africinvest.erp.dto.configuration;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.dto.userManagement.RoleDto;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthorizedUsersByOperationDto {

  private Long id;

  private List<RoleDto> authorizedRoles;

  private List<AIUserDto> blackListUsers;

  private List<AIUserDto> whiteListUsers;

  private List<AIUserDto> blackListUsersChoiceList;

  private List<AIUserDto> authorizedUsers;

  private OperationTypeEnum operation;

  public AuthorizedUsersByOperationDto() {
    this.authorizedRoles = new ArrayList<RoleDto>();
    this.blackListUsers = new ArrayList<AIUserDto>();
    this.authorizedUsers = new ArrayList<AIUserDto>();
    this.whiteListUsers = new ArrayList<AIUserDto>();
    this.blackListUsersChoiceList = new ArrayList<AIUserDto>();
  }
}
