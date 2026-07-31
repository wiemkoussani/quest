package com.africinvest.utils;

public class EntityJointConditionStatement {

  private String firstJointColumn;

  private String secondJointColumn;

  private String operator;

  private EntityJointConfiguration firstJointStatement;

  private EntityJointConfiguration secondJointStatement;

  public EntityJointConditionStatement(String firstJointColumn, String secondJointColumn,
      String operator) {
    this.firstJointColumn = firstJointColumn;
    this.secondJointColumn = secondJointColumn;
    this.operator = operator;
  }

  public EntityJointConditionStatement(String firstJointColumn, String operator) {
    this.firstJointColumn = firstJointColumn;
    this.operator = operator;
  }

  public EntityJointConditionStatement(String firstJointColumn,
      EntityJointConfiguration secondJointStatement,
      String operator) {
    this.firstJointColumn = firstJointColumn;
    this.secondJointStatement = secondJointStatement;
    this.operator = operator;
  }

  public String getFirstJointColumn() {
    return firstJointColumn;
  }

  public void setFirstJointColumn(String firstJointColumn) {
    this.firstJointColumn = firstJointColumn;
  }

  public String getSecondJointColumn() {
    return secondJointColumn;
  }

  public void setSecondJointColumn(String secondJointColumn) {
    this.secondJointColumn = secondJointColumn;
  }

  public String getOperator() {
    return operator;
  }

  public void setOperator(String operator) {
    this.operator = operator;
  }

  public EntityJointConfiguration getFirstJointStatement() {
    return firstJointStatement;
  }

  public void setFirstJointStatement(EntityJointConfiguration firstJointStatement) {
    this.firstJointStatement = firstJointStatement;
  }

  public EntityJointConfiguration getSecondJointStatement() {
    return secondJointStatement;
  }

  public void setSecondJointStatement(EntityJointConfiguration secondJointStatement) {
    this.secondJointStatement = secondJointStatement;
  }

}
