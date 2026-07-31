package com.africinvest.erp.dto.formBuilder;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class CustomFieldValueDto {

  private CustomFieldValueCompositeKeyDto id;
  private CustomFieldDto customField;
  private SubmittedFormDto submittedForm;
  @Deprecated
  private String value;
  @Deprecated
  private List<String> extraValues;
  @Deprecated
  private List<String> fieldValues;
  private List<SingularValueDto> values;

  public CustomFieldValueDto() {
    extraValues = new ArrayList<>();
    fieldValues = new ArrayList<>();
    values = new ArrayList<>();
  }

  public boolean isValueValid() {
    return this.values.size() > 0 &&
        this.values.get(0).getValue() != null &&
        !this.values.get(0).getValue().equals("");
  }
}
