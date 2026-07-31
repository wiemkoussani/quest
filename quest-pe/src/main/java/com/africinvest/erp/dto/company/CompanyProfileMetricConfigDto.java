package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.deliverables.TemplateDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyProfileMetricConfigDto {

  private Long id;

  private CompanyProfileDto companyProfile;

  private List<TemplateDto> templates;

  private Integer numberOfColumn;

  private boolean sortColumn;

  private boolean adaptable;
}
