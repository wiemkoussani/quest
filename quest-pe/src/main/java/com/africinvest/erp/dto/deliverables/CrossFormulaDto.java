package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.parameter.OrderedParameterDto;

public class CrossFormulaDto {

  private Long id;
  private String identifier;
  private String operation;
  private TemplateDto template;
  private MetricValueDto metric;
  private OrderedParameterDto scenario;
  private String periodicity;
  private Integer yearStart;
  private Integer yearEnd;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getIdentifier() {
    return identifier;
  }

  public void setIdentifier(String identifier) {
    this.identifier = identifier;
  }

  public String getOperation() {
    return operation;
  }

  public void setOperation(String operation) {
    this.operation = operation;
  }

  public TemplateDto getTemplate() {
    return template;
  }

  public void setTemplate(TemplateDto template) {
    this.template = template;
  }

  public MetricValueDto getMetric() {
    return metric;
  }

  public void setMetric(MetricValueDto metric) {
    this.metric = metric;
  }

  public OrderedParameterDto getScenario() {
    return scenario;
  }

  public void setScenario(OrderedParameterDto scenario) {
    this.scenario = scenario;
  }

  public String getPeriodicity() {
    return periodicity;
  }

  public void setPeriodicity(String periodicity) {
    this.periodicity = periodicity;
  }

  public Integer getYearStart() {
    return yearStart;
  }

  public void setYearStart(Integer yearStart) {
    this.yearStart = yearStart;
  }

  public Integer getYearEnd() {
    return yearEnd;
  }

  public void setYearEnd(Integer yearEnd) {
    this.yearEnd = yearEnd;
  }
}
