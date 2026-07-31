package com.africinvest.erp.dto.userManagement;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AIUserValidationDto extends AIUserDto {

  private boolean validated;

  public AIUserValidationDto() {
    super();
  }

  public AIUserValidationDto(AIUserDto userDto) {
    super();
    setId(userDto.getId());
    setFirstName(userDto.getFirstName());
    setLastName(userDto.getLastName());
    setEmail(userDto.getEmail());
  }
}
