package com.africinvest.erp.dto.formBuilder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomTabViewValuesDto {
  private Long id;
  private Long entityId;
  private SubmittedFormDto submittedForm;
}
