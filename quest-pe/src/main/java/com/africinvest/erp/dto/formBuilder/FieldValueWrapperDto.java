package com.africinvest.erp.dto.formBuilder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FieldValueWrapperDto {
  private String fieldType;
  private Object value;
}
