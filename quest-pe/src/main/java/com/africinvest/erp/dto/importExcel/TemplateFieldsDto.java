package com.africinvest.erp.dto.importExcel;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TemplateFieldsDto {

  private List<String> fields;
  private List<String> requiredFields;
}
