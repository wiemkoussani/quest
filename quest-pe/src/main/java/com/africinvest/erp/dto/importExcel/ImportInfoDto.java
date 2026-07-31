package com.africinvest.erp.dto.importExcel;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImportInfoDto {

  private int row;
  private String sheetName;
  private List<ImportErrorDto> errors;

  public ImportInfoDto(int row, List<ImportErrorDto> errors) {
    this.row = row;
    this.errors = errors;
  }

  public ImportInfoDto(String sheetName, List<ImportErrorDto> errors) {
    this.sheetName = sheetName;
    this.errors = errors;
  }
}
