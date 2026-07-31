package com.africinvest.erp.exception;

public class DeliverableTokenIdentifierIsUndefinedException extends DeliverableException {

  private int columnIndex;
  private String sheetName;
  private String templateFullPeriodIdentifier;

  public DeliverableTokenIdentifierIsUndefinedException() {
    super();
  }

  public int getColumnIndex() {
    return columnIndex;
  }

  public void setColumnIndex(int columnIndex) {
    this.columnIndex = columnIndex;
  }

  public String getSheetName() {
    return sheetName;
  }

  public void setSheetName(String sheetName) {
    this.sheetName = sheetName;
  }

  public String getTemplateFullPeriodIdentifier() {
    return templateFullPeriodIdentifier;
  }

  public void setTemplateFullPeriodIdentifier(String templateFullPeriodIdentifier) {
    this.templateFullPeriodIdentifier = templateFullPeriodIdentifier;
  }

  public void setCoordinate(int columnIndex, String sheetName,
      String templateFullPeriodIdentifier) {
    this.columnIndex = columnIndex;
    this.sheetName = sheetName;
    this.templateFullPeriodIdentifier = templateFullPeriodIdentifier;
  }

  @Override
  public String generateDescription() {
    return
        "Error: Company & period identifier format is invalid, please check identifier in [Sheet: "
            + this.sheetName + "] [Identifier: " + this.templateFullPeriodIdentifier
            + "] (Line: 0 Column: " + columnIndex + ")";
  }
}
