package com.africinvest.erp.service.Mission;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.mission.BudgetDto;
import com.africinvest.erp.dto.mission.MissionBudgetFilterDto;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface IBudgetService {

  void deleteBudget(Long id);

  @Transactional
  void saveBudget(Long requestId, BudgetDto budgetDto);

  ResultListWrapper<BudgetDto> getBudgetsPage(MissionBudgetFilterDto filter, PageRequest pageRequest, SpecificationConfig specificationConfig);
}
