package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.company.CompanyProfileDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplateAffectationParameters {

  private List<TemplateDto> templates = new ArrayList<>();
  private List<String> companies = new ArrayList<>();
  private List<CompanyProfileDto> companyProfiles = new ArrayList<>();
  private List<TemplateGroupDto> templateGroups = new ArrayList<>();
}
