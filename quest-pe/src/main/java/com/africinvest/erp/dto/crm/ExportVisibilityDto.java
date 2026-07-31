package com.africinvest.erp.dto.crm;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ExportVisibilityDto {
  String headerKey;
  String fieldName;
  String translatedHeader;
  Boolean isColumnInvisible;
}
