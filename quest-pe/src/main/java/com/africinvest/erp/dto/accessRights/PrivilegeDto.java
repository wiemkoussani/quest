package com.africinvest.erp.dto.accessRights;


import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class PrivilegeDto {

  private Long id;
  private Long level;
  private Set<String> viewSet;
  private Set<String> editSet;
}