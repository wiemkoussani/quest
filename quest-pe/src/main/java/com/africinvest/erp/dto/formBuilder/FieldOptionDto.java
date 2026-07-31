package com.africinvest.erp.dto.formBuilder;

import lombok.Data;

@Data
public class FieldOptionDto {

  private Long id;
  private String optionName;
  private int order;
  private CustomFieldDto parentField;
  private String frenchOptionName;
}
