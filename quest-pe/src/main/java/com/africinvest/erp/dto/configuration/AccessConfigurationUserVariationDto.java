package com.africinvest.erp.dto.configuration;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccessConfigurationUserVariationDto {

  private List<AIUserDto> addedUsers;

  private List<AIUserDto> deletedUsers;

  public AccessConfigurationUserVariationDto() {
    this.addedUsers = new ArrayList<AIUserDto>();
    this.deletedUsers = new ArrayList<AIUserDto>();
  }
}
