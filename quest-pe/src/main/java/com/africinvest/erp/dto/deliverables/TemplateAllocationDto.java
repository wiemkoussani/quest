package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.enumerations.TemplateAllocationStrategyEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplateAllocationDto {

  private List<TemplateRuleDto> rules = new ArrayList<>();
  private TemplateAllocationStrategyEnum defaultStrategy;
  private List<TemplateDto> customAffectationTemplates = new ArrayList<>();
  private boolean saveWithExecution = false;

  public TemplateAllocationDto() {
    this.rules = new ArrayList<>();
    this.defaultStrategy = TemplateAllocationStrategyEnum.NONE;
    this.saveWithExecution = true;
    this.customAffectationTemplates = new ArrayList<>();
  }
}
