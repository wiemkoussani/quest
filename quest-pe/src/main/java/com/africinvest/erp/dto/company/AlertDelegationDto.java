package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlertDelegationDto {
  private Long id;
  private AIUserDto delegate;
}
