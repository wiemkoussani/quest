package com.africinvest.erp.domain.commons;

import java.util.ArrayList;
import java.util.List;

public class SpecificationConfig {

  private String sortField = "id";
  private String order = "ASC";
  private String groupByField = "";
  private String searchTerm = "";
  private List<String> searchFields = new ArrayList<>();

  public SpecificationConfig() {
  }

  public SpecificationConfig(String sortField, String order, String groupByField,
      String searchTerm) {
    this.sortField = sortField;
    this.order = order;
    this.groupByField = groupByField;
    this.searchTerm = searchTerm;
  }
  public SpecificationConfig(String sortField, String order) {
    this.sortField = sortField;
    this.order = order;
  }

  public SpecificationConfig(String sortField, String order,
                             String searchTerm) {
    this.sortField = sortField;
    this.order = order;
    this.searchTerm = searchTerm;
  }

  public String getSortField() {
    return sortField;
  }

  public void setSortField(String sortField) {
    this.sortField = sortField;
  }

  public String getOrder() {
    return order;
  }

  public void setOrder(String order) {
    this.order = order;
  }

  public String getGroupByField() {
    return groupByField;
  }

  public void setGroupByField(String groupByField) {
    this.groupByField = groupByField;
  }

  public String getSearchTerm() {
    return searchTerm;
  }

  public void setSearchTerm(String searchTerm) {
    this.searchTerm = searchTerm;
  }

  public List<String> getSearchFields() {
    return searchFields;
  }

  public void setSearchFields(List<String> searchFields) {
    this.searchFields = searchFields;
  }
}
