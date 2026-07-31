package com.africinvest.erp.dto.document;

import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentSourceModuleDto {

  private String sectionName;
  private CustomFormModulesEnum moduleName;


  public DocumentSourceModuleDto(String sectionName, CustomFormModulesEnum moduleName) {
    this.sectionName = sectionName;
    this.moduleName = moduleName;
  }
}
