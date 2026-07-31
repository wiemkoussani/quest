package com.africinvest.erp.dto.formBuilder;

import com.africinvest.erp.dto.parameter.EnvironmentOverviewFieldsDto;
import com.africinvest.erp.dto.workflow.OverviewFieldsDto;
import com.africinvest.erp.enumerations.CustomFieldTypeEnum;
import com.africinvest.erp.enumerations.SearchableEntityEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class CustomFieldDto {

  private Long id;
  private String fieldName;
  private String description;
  private int order;
  private boolean required;
  private CustomFieldTypeEnum fieldType;
  private List<SearchableEntityEnum> relatedTo;
  private CustomFieldSetDto parentFieldSet;
  private List<FieldOptionDto> options;
  private List<CustomFieldValueDto> customFieldValues;
  private OverviewFieldsDto relatedOverviewField;
  private OverviewFieldsDto retrievedOverviewField;
  private EnvironmentOverviewFieldsDto relatedEnvironmentOverviewField;
  private CustomFieldDto parentField;
  private List<CustomFieldDto> subFields;
  private VisibilityConfigurationDto visibilityConfiguration;
  private Boolean updateVisibilityOnChange;
  private String formula;
  private String formulaDetails;
  private String htmlId;
  private String frenchFieldName;

  public CustomFieldDto() {
    options = new ArrayList<>();
    customFieldValues = new ArrayList<>();
    relatedTo = new ArrayList<>();
    subFields = new ArrayList<>();
  }
}
