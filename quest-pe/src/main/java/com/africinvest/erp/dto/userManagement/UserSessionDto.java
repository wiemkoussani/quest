package com.africinvest.erp.dto.userManagement;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class UserSessionDto {

  private Long id;

  private AIUserDto user;

  private CompanyPortalUserDto cpUser;

  private String token;

  private String ipAddress;

  private String browserName;

  private Date createdAt;
}
