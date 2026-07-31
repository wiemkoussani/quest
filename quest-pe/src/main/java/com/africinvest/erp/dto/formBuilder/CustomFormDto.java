package com.africinvest.erp.dto.formBuilder;

import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class CustomFormDto {

  private Long id;
  private SubModuleScopeEnum entityScope;
  private List<CustomFieldSetDto> fieldSets;

  private List<Long> deletedFieldsetsIds;
  private List<Long> deletedFieldsIds;
  private List<Long> deletedOptionsIds;
  private List<CustomFieldDto> deletedSubFields;
  private CustomFormVisibilityMapDto customFormVisibilityMap;

  private CustomFormModulesEnum parentModule;

  public CustomFormDto() {
    fieldSets = new ArrayList<>();
    deletedFieldsetsIds = new ArrayList<>();
    deletedFieldsIds = new ArrayList<>();
    deletedOptionsIds = new ArrayList<>();
    deletedSubFields = new ArrayList<>();
    customFormVisibilityMap = new CustomFormVisibilityMapDto();
  }
}
