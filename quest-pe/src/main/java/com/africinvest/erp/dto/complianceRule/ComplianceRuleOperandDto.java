package com.africinvest.erp.dto.complianceRule;

import com.africinvest.erp.enumerations.RuleOperatorEnum;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComplianceRuleOperandDto {

  private Long id;
  private ComplianceEntityFieldDto field;
  private ComplianceOperatorDto operator;
  private RuleOperatorEnum nextOperandOperation;
  private ComplianceRuleDto subRule;
  private List<Object> values;
  private String collectionOperator;
  private Integer sortRank;

}
