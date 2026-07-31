package com.africinvest.erp.dto.importExcel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportErrorInfo {

  private ImportInfo importInfo;
  private String colName;
  private String cellValue;
  private ImportErrorType errorType;
}
