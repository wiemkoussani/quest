package com.africinvest.erp.dto.complianceRule;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceEntityFieldFilterDto {
  private Long id;
  private String field;
  private String className;
  private List<String> fieldValues;
}
