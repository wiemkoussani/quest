package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.deliverable.TemplatePeriod;
import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricRuleDto {

  private Long id;

  private String name;

  private List<CompanyProfileDto> companyProfiles;

  private List<AfricinvestEntityDto> includedCompanies;

  private List<AfricinvestEntityDto> excludedCompanies;

  private List<TemplatePeriod> associatedTemplates;

  private boolean overrideable;

  private boolean replaceable;

  private boolean forcedVisibility;

  public MetricRuleDto() {
    this.includedCompanies = new ArrayList<AfricinvestEntityDto>();
    this.excludedCompanies = new ArrayList<AfricinvestEntityDto>();
    this.associatedTemplates = new ArrayList<TemplatePeriod>();
  }
}
