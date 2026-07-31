package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BenefitNameTypeDto {

  private Long id;
  private String value;
  private GrantTypeEnum type;

  private boolean active;

  private int sortRank;
}
