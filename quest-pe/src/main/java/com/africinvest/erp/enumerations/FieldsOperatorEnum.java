package com.africinvest.erp.enumerations;

public enum FieldsOperatorEnum {
  TYPE_IS("Type is", false),
  IN("In", true),
  NOT_IN("Not In", true),
  LIKE("Like", false),
  LIKE_END("Like End", false),
  LIKE_START("Like Start", false),
  GREATER_THAN("Grater Than ", false),
  LESS_THAN("Less Than ", false),
  GREATER_THAN_EQUAL("Gratere Than Equal", false),
  LESS_THAN_EQUAL("Less Than Equal", false),
  EQUALS("Equal", false),
  NOT_EQUAL("Not Equal", false),
  IS("Is", false),
  BEFORE("Before", false),
  AFTER("After", false),
  BETWEEN("Between", false);
  private boolean isMultiple;
  private String name;

  FieldsOperatorEnum(String name, boolean isMultiple) {
    this.isMultiple = isMultiple;
    this.name = name;
  }

  public boolean isMultiple() {
    return isMultiple;
  }

  public void setMultiple(boolean multiple) {
    isMultiple = multiple;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
}
