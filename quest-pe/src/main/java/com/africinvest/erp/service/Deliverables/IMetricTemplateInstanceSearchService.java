package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.deliverable.CrossFormula;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.dto.deliverables.CrossFormulaValueReqDto;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.enumerations.PeriodTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import java.util.List;
import java.util.Set;

public interface IMetricTemplateInstanceSearchService {

  List<MetricTemplateInstance> findAllBySpecifications(Long companyId, String category,
      Set<Long> templateIds);

  List<MetricTemplateInstance> findAllBySpecifications(Long companyId, String category,
      Set<Long> configTemplateIds,
      List<String> identifiers, List<Long> scenarios);

  List<MetricTemplateInstance> findAllBySpecifications(Long companyId, String category,
      Set<Long> configTemplateIds,
      List<String> identifiers, List<Long> scenarios, List<Integer> integers,
      List<PeriodTypeEnum> periodTypeEnums);

  List<MetricTemplateInstance> findAllBySpecificationReturnEmptyIfScenarioEmpty(Long companyId,
      String category,
      Set<Long> templateIds, List<String> identifiers, List<Long> scenario, List<Integer> years,
      List<PeriodTypeEnum> periodicity);

  List<MetricTemplateInstance> findAllAtEntry(Long companyId, String category,
      QuestAppTypeEnum client);

  List<MetricTemplateInstance> findCrossFormulaInputs(CrossFormulaValueReqDto req,
      CrossFormula crossFormula);

  /* return templates and scenarios only */ MetricFilterDto getFilterParameters(Long companyId,
      String category);

}
