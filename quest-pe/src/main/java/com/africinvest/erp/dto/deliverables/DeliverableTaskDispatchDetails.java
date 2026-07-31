package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverableTaskDispatchDetails {

  private Long id;

  private List<AIUserDto> userValidators;

  private List<CompanyNameDto> companyValidators;

  private List<PeriodDto> scenarioPeriods;

  private List<TemplateDto> templateList;

  private String templateSelectionStrategy;

  private List<ParameterDto> categoryList;

  public DeliverableTaskDispatchDetails() {
    this.userValidators = new ArrayList<>();
    this.companyValidators = new ArrayList<>();
    this.scenarioPeriods = new ArrayList<>();
    this.templateList = new ArrayList<>();
    this.categoryList = new ArrayList<>();
  }
}
