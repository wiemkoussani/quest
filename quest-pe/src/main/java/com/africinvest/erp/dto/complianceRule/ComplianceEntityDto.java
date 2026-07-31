package com.africinvest.erp.dto.complianceRule;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComplianceEntityDto {

  private Long id;
  private String classPath;
  private String name;
  private String nameAttribute;
  private Boolean nameAttributeOfTypeString;
  private Boolean extendsAfricinvestEntity;


}
