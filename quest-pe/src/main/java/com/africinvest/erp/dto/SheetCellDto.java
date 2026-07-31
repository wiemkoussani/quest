package com.africinvest.erp.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SheetCellDto {

  private String value;

  private int cellType;

  private String hexColor;

  private Boolean bold;

  private Boolean isMergedCell;

  private Boolean isMergedLinkedCell;

  private int firstColGroup;

  private int firstRowGroup;

  private int colGroupCount;

  private int rowGroupCount;

  public SheetCellDto() {
  }


  public SheetCellDto(String value, int cellType, String hexColor, Boolean bold) {
    setValue(value);
    setCellType(cellType);
    setHexColor(hexColor);
    setBold(bold);
    setIsMergedCell(false);
    setIsMergedLinkedCell(false);
  }
}
