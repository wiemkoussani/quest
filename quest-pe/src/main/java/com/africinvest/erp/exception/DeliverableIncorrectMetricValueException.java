package com.africinvest.erp.exception;

public class DeliverableIncorrectMetricValueException extends DeliverableException {

  private int lineIndex;
  private int columnIndex;
  private String sheetName;
  private String templateFullPeriodIdentifier;
  private String metricFullLabel;

  public DeliverableIncorrectMetricValueException() {
    super();
  }

  public DeliverableIncorrectMetricValueException(String details) {
    super(details);
  }

  public int getLineIndex() {
    return lineIndex;
  }

  public void setLineIndex(int lineIndex) {
    this.lineIndex = lineIndex;
  }

  public int getColumnIndex() {
    return columnIndex;
  }

  public void setColumnIndex(int columnIndex) {
    this.columnIndex = columnIndex;
  }

  public void setCoordinate(int lineIndex, int columnIndex, String sheetName,
      String companyPeriodIdentifier, String metricFullLabel) {
    this.lineIndex = lineIndex;
    this.columnIndex = columnIndex;
    this.sheetName = sheetName;
    this.metricFullLabel = metricFullLabel;
    this.templateFullPeriodIdentifier = companyPeriodIdentifier;
  }

  public String getMetricFullLabel() {
    return metricFullLabel;
  }

  public void setMetricFullLabel(String metricFullLabel) {
    this.metricFullLabel = metricFullLabel;
  }

  public String getTemplateFullPeriodIdentifier() {
    return templateFullPeriodIdentifier;
  }

  public void setTemplateFullPeriodIdentifier(String templateFullPeriodIdentifier) {
    this.templateFullPeriodIdentifier = templateFullPeriodIdentifier;
  }

  public String getSheetName() {
    return sheetName;
  }

  public void setSheetName(String sheetName) {
    this.sheetName = sheetName;
  }


  @Override
  public String generateDescription() {
    return "Error: A metric's value is invalid, please check value in [Sheet: " + this.sheetName
        + "] [Identifier: " + this.metricFullLabel + "] [Metric Label: "
        + this.templateFullPeriodIdentifier + "] (Line: " + lineIndex + " Column: " + columnIndex
        + ") Details: " + this.getMessage();
  }
}
