package com.africinvest.erp.dto.complianceRule;

import com.africinvest.erp.enumerations.ParameterTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ComplianceEntityFieldDto {

  private Long id;
  private String fieldName;
  private Boolean fieldOfEntityType;
  private List<String> entityFieldTypes;
  private String fieldType;
  private Boolean collection;
  private List<String> possibleValues;
  private List<ComplianceOperatorDto> fieldOperators;
  private Boolean fieldTypeExtendsAfricinvest;
  private Boolean enumField;
  private Boolean namedEntity;
  private Boolean namedEntityWithString;
  private String entityName;
  private boolean alertRoleField;

  private List<ParameterTypeEnum> parameterTypes;

  private List<ComplianceEntityFieldFilterDto> filters;

  public ComplianceEntityFieldDto() {
  }
}
