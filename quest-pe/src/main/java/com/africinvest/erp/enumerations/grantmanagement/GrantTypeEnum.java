package com.africinvest.erp.enumerations.grantmanagement;

public enum GrantTypeEnum {
  REGIONAL_DEVELOPMENT_GRANT("Prime de développement régional"),
  ECONOMIC_PERFORMANCE("Performance Economique"),
  PRIORITY_SECTORS("Secteurs Prioritaires"),
  ECONOMIC_SECTORS("Filières Economiques"),
  NATIONAL_INTEREST_PROJECT("Projets d’intérêt national"),
  SUSTAINABLE_DEVELOPMENT("Développement Durable"),
  INFRASTRUCTURE_EXPENSES("Dépenses d'infrastructure");


  public String value;

  GrantTypeEnum(String value) {
    this.value = value;
  }

}
