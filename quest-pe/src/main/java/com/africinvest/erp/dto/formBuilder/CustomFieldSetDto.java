package com.africinvest.erp.dto.formBuilder;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CustomFieldSetDto {

  private Long id;
  private String htmlId;
  private String fieldsetName;
  private int order;
  private boolean staticFieldset;
  private CustomFormDto customForm;
  private List<CustomFieldDto> fields;
  private VisibilityConfigurationDto visibilityConfiguration;

  private Boolean invisible;

  public CustomFieldSetDto() {
    fields = new ArrayList<>();
  }
}
