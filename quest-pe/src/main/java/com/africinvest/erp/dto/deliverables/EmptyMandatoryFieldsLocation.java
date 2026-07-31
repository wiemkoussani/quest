package com.africinvest.erp.dto.deliverables;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmptyMandatoryFieldsLocation {

  private String template;

  private String identifier;

  private String Metric;

  public EmptyMandatoryFieldsLocation(String template, String identifier, String metric) {
    this.template = template;
    this.identifier = identifier;
    Metric = metric;
  }
}
