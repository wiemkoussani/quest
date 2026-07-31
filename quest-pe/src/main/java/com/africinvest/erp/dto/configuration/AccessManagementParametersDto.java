package com.africinvest.erp.dto.configuration;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccessManagementParametersDto {

  private List<AIUserDto> users;

  public AccessManagementParametersDto() {
    this.users = new ArrayList<AIUserDto>();
  }
}
