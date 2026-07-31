package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.deliverables.TemplateAffectationParameters;
import com.africinvest.erp.dto.deliverables.TemplateAllocationDto;
import com.africinvest.erp.dto.deliverables.TemplateDefaultAllocationDto;
import com.africinvest.erp.dto.deliverables.TemplateRuleDto;

import java.util.List;

public interface ITemplateAffectationService {

  TemplateAffectationParameters getTemplateAffectationParameters();

  List<TemplateRuleDto> getTemplateRules(String category);

  void saveTemplateRules(String category, TemplateAllocationDto templateAllocationDto);

  void deleteTemplateRule(Long ruleId);

  TemplateDefaultAllocationDto getTemplateDefaultAllocationByCategory(String category);

}
