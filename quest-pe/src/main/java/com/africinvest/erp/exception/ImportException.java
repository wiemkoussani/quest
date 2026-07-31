package com.africinvest.erp.exception;

import com.africinvest.erp.domain.userManagement.AIUser;

public class ImportException {

  private String field;

  private AIUser user;

  private int row;

  private int column;

  private String cellValue;

  private String relatedTo;

  public ImportException() {

  }

  public ImportException(AIUser user, String relatedTo, int row, int column, String cellValue) {
    this.user = user;
    this.relatedTo = relatedTo;
    this.row = row;
    this.column = column;
    this.cellValue = cellValue;
  }

  public String getField() {
    return field;
  }

  public void setField(String field) {
    this.field = field;
  }

  public AIUser getUser() {
    return user;
  }

  public void setUser(AIUser user) {
    this.user = user;
  }

  public int getRow() {
    return row;
  }

  public void setRow(int row) {
    this.row = row;
  }

  public int getColumn() {
    return column;
  }

  public void setColumn(int column) {
    this.column = column;
  }

  public String getCellValue() {
    return cellValue;
  }

  public void setCellValue(String cellValue) {
    this.cellValue = cellValue;
  }

  public String getRelatedTo() {
    return relatedTo;
  }

  public void setRelatedTo(String relatedTo) {
    this.relatedTo = relatedTo;
  }

}
