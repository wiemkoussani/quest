package com.africinvest.erp.service.impl.Investor;

import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.parameter.GlobalParameter;
import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.dto.deliverables.ScenariosVisibilityParams;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.repository.parameter.GlobalParameterRepository;
import com.africinvest.erp.service.Investor.IInvestorScenariosVisibilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InvestorScenariosVisibilityServiceImpl implements IInvestorScenariosVisibilityService {


  private final ParameterMapper parameterMapper;

  private final GlobalParameterRepository globalParameterRepository;

  @Transactional
  public ScenariosVisibilityParams saveScenariosVisibility(ScenariosVisibilityParams params) {
    GlobalParameter config = new GlobalParameter();
    for (OrderedParameterDto scenario : params.getScenarios()) {
      config.getScenario()
          .add(this.parameterMapper.orderedParameterDtoToOrderedParameter(scenario));
    }
    config.setWithoutScenarioIncluded(params.isWithoutScenarioIncluded());
    globalParameterRepository.save(config);
    return params;
  }

  @Override
  public ScenariosVisibilityParams getScenariosVisibility() {
    ScenariosVisibilityParams result = new ScenariosVisibilityParams();
    List<GlobalParameter> config = globalParameterRepository.findOrderByIdDesc();
    if (config.isEmpty()) {
      return result;
    }
    for (OrderedParameter scenario : config.get(0).getScenario()) {
      result.getScenarios().add(parameterMapper.orderedParameterToOrderedParameterDto(scenario));
    }
    result.setWithoutScenarioIncluded(config.get(0).isWithoutScenarioIncluded());
    return result;
  }

}
