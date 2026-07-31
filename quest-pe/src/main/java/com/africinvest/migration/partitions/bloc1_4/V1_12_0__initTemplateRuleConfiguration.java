package com.africinvest.migration.partitions.bloc1_4;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.deliverables.TemplateAllocationDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.TemplateAllocationStrategyEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Deliverables.ITemplateAffectationService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;

public class V1_12_0__initTemplateRuleConfiguration extends BaseJavaMigration {

  private final ITemplateAffectationService templateAffectationService = SpringUtility.getBean(ITemplateAffectationService.class);
  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<Parameter> categories = parameterRepository
        .findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.METRIC_CATEGORY);
    for (Parameter category : categories) {
      TemplateAllocationDto templateAllocationDto = new TemplateAllocationDto();
      templateAllocationDto.setDefaultStrategy(TemplateAllocationStrategyEnum.ALL);
      templateAllocationDto.setSaveWithExecution(true);
      this.templateAffectationService.saveTemplateRules(category.getValue(), templateAllocationDto);
    }
  }

}
