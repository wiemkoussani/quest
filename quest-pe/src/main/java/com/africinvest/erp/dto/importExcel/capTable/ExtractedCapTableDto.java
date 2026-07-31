package com.africinvest.erp.dto.importExcel.capTable;

import com.africinvest.erp.dto.importExcel.ImportErrorDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtractedCapTableDto {

  private CapTableAndOperations entity;
  private String sheetName;
  private List<ImportErrorDto> errors;
}
