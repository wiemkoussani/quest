package com.africinvest.erp.dto.importExcel;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImportErrorDto {

  private String fieldName;
  private String fieldValue;
  private ImportErrorType type;
  private int row;
  private int cell;
}
