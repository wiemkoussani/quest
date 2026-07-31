package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.enumerations.TemplateAllocationStrategyEnum;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplateDefaultAllocationDto {

  private Long id;
  private String category;
  private TemplateAllocationStrategyEnum defaultStrategy;
  private Set<TemplateDto> customAffectationTemplates = new HashSet<>();
}
