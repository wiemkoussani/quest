package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ExcludedUsersAndCompanies {

  private List<AfricinvestEntityDto> users;
  private List<AfricinvestEntityDto> companies;

  public ExcludedUsersAndCompanies() {
    users = new ArrayList<>();
    companies = new ArrayList<>();
  }

  @Deprecated
  public AIUserDto toAIUserDto(AIUser user) {
    AIUserDto userDto = new AIUserDto();
    if (user.getId() != null) {
      userDto.setId(user.getId());
    }
    if (user.getFirstName() != null) {
      userDto.setFirstName(user.getFirstName());
    }
    if (user.getLastName() != null) {
      userDto.setLastName(user.getLastName());
    }
    if (user.getEmail() != null) {
      userDto.setEmail(user.getEmail());
    }
    return userDto;
  }
}
