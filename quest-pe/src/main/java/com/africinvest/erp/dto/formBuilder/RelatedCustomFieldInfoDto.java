package com.africinvest.erp.dto.formBuilder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class RelatedCustomFieldInfoDto {
  private String translatedFieldName;
  private String fieldsetName;
  private Boolean isCustomField;
}
