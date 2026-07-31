package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricsRuleParametersDto {

  private List<TemplateDto> templates;
  private List<CompanyProfileDto> companyProfiles;
  private List<OrderedParameterDto> scenarios;
  private List<ParameterDto> categories;

  public MetricsRuleParametersDto() {
    this.templates = new ArrayList<>();
    this.companyProfiles = new ArrayList<>();
    this.scenarios = new ArrayList<>();
    this.categories = new ArrayList<>();
  }
}
