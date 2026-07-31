package com.africinvest.erp.dto.userManagement;

import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AIUserLogInfoDto {

  private Long id;

  private String ipAddress;

  private String location;

  private Date logDate;

  public AIUserLogInfoDto() {

  }
}
