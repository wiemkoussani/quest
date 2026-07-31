package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplateRuleDto {

  private Long id;
  private ParameterDto category;
  private Set<String> companiesShortName = new HashSet<>();
  private Set<CompanyProfileDto> companyProfiles = new HashSet<>();
  private Set<TemplateDto> templates = new HashSet<>();
  private Set<TemplateGroupDto> templateGroups = new HashSet<>();
  private int order;
}
