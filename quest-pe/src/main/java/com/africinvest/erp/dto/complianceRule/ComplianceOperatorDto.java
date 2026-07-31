package com.africinvest.erp.dto.complianceRule;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComplianceOperatorDto {

  private Long id;
  private String name;
  private Boolean multiple;
  private Integer argumentCount;
  private boolean typeIsOperator;
  private boolean followsRuleOperator;

}
