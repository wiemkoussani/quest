package com.africinvest.erp.dto.complianceRule;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class EntitySearchDto {

  private String partialName;
  private List<String> classPaths;
  private Boolean namedWithString;
  private String entityName;
  private List<ComplianceEntityFieldFilterDto> filters;
}
