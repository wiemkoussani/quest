package com.africinvest.erp.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricCompanyTemplateInstance {

  private Long companyId;

  private String companyName;

  private String submission;

  private String identifier;

  private String template;

  private String officeName;

  private String countryName;

  private String internalSector;

  private List<String> sectors = new ArrayList<>();

  private List<String> funds = new ArrayList<>();

  public MetricCompanyTemplateInstance(Long companyId, String companyName, String submission,
      String identifier, String template, String officeName, String countryName,
      String internalSector) {
    this.companyId = companyId;
    this.companyName = companyName;
    this.submission = submission;
    this.identifier = identifier;
    this.template = template;
    this.officeName = officeName;
    this.countryName = countryName;
    this.internalSector = internalSector;
  }

  public MetricCompanyTemplateInstance(Long companyId, String companyName, String submission,
      String identifier, String template) {
    this.companyId = companyId;
    this.companyName = companyName;
    this.submission = submission;
    this.identifier = identifier;
    this.template = template;
  }
}
