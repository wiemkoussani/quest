package com.africinvest.erp.dto.importExcel;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TemplateHeader {

  private String name;
  private boolean isRequired;
  private CellTypeEnum cellType;
  private int index;

  public TemplateHeader(String name, boolean isRequired, CellTypeEnum cellType) {
    this.name = name;
    this.isRequired = isRequired;
    this.cellType = cellType;
  }
}
