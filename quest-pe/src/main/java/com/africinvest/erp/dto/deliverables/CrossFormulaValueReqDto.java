package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.deliverable.Period;

import java.util.Date;

public class CrossFormulaValueReqDto {

  private String crossFormulaIdentifier;

  private Long companyId;

  private Date sourceDate;

  private Long metricTemplateInstanceId;


  private Period period;


  public CrossFormulaValueReqDto() {
  }

  public CrossFormulaValueReqDto(String crossFormulaIdentifier, Long companyId, Date date) {
    this.crossFormulaIdentifier = crossFormulaIdentifier;
    this.companyId = companyId;
    this.sourceDate = date;

  }

  public String getCrossFormulaIdentifier() {
    return crossFormulaIdentifier;
  }

  public void setCrossFormulaIdentifier(String crossFormulaIdentifier) {
    this.crossFormulaIdentifier = crossFormulaIdentifier;
  }

  public Long getCompanyId() {
    return companyId;
  }

  public void setCompanyId(Long companyId) {
    this.companyId = companyId;
  }

  public Date getSourceDate() {
    return sourceDate;
  }

  public void setSourceDate(Date sourceDate) {
    this.sourceDate = sourceDate;
  }

  public Long getMetricTemplateInstanceId() {
    return metricTemplateInstanceId;
  }

  public void setMetricTemplateInstanceId(Long metricTemplateInstanceId) {
    this.metricTemplateInstanceId = metricTemplateInstanceId;
  }

  public Period getPeriod() {
    return period;
  }

  public void setPeriod(Period period) {
    this.period = period;
  }

}
