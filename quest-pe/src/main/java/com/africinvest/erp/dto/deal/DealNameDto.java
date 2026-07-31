package com.africinvest.erp.dto.deal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealNameDto {

  private Long id;

  private String companyName;

  private String fundShortName;

  private String dealName;

  private String dealShortName;

  private String type = "DEAL";

  private String concreteStatus;
}
