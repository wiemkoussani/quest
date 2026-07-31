package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.company.CompanyProfileDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkflowRuleDto {

  private Long id;

  private String name;

  private List<CompanyProfileDto> companyProfiles;

  private Long rank;

  private CustomWorkflowDto workflow;

  public WorkflowRuleDto() {
    this.companyProfiles = new ArrayList<>();
  }
}
