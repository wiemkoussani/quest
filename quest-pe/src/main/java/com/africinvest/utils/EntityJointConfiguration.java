package com.africinvest.utils;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaQuery;

public class EntityJointConfiguration {

  private String entityFullName;

  private String entityName;

  private List<String> query;

  private List<Long> result;

  private String errorMsg;

  private String description;

  private List<CriteriaQuery<?>> criteriaQueries;

  public EntityJointConfiguration(String entityFullName, String entityName, List<String> query,
      String errorMsg, String description) {
    this.entityFullName = entityFullName;
    this.query = query;
    this.result = new ArrayList<Long>();
    this.errorMsg = errorMsg;
    this.entityName = entityName;
    this.description = description;
    this.criteriaQueries = new ArrayList<>();
  }

  public EntityJointConfiguration() {
    this.result = new ArrayList<>();
    this.criteriaQueries = new ArrayList<>();
    this.query = new ArrayList<>();
  }

  public EntityJointConfiguration(String entityFullName, String entityName, List<CriteriaQuery<?>> criteriaQueries) {
    this.entityFullName = entityFullName;
    this.entityName = entityName;
    this.criteriaQueries = criteriaQueries;
    this.result = new ArrayList<>();
    this.query = new ArrayList<>();
  }

  public String getEntityFullName() {
    return entityFullName;
  }

  public void setEntityFullName(String entityFullName) {
    this.entityFullName = entityFullName;
  }

  public List<String> getQuery() {
    return query;
  }

  public void setQuery(List<String> query) {
    this.query = query;
  }

  public List<Long> getResult() {
    return result;
  }

  public void setResult(List<Long> result) {
    this.result = result;
  }

  public String getErrorMsg() {
    return errorMsg;
  }

  public void setErrorMsg(String errorMsg) {
    this.errorMsg = errorMsg;
  }

  public String getEntityName() {
    return entityName;
  }

  public void setEntityName(String entityName) {
    this.entityName = entityName;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public List<CriteriaQuery<?>> getCriteriaQueries() {
    return criteriaQueries;
  }

  public void setCriteriaQueries(List<CriteriaQuery<?>> criteriaQueries) {
    this.criteriaQueries = criteriaQueries;
  }
}
