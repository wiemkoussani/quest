package com.africinvest.erp.converters.mappers.mission;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.mission.Budget;
import com.africinvest.erp.dto.mission.BudgetDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface BudgetMapper {
  BudgetDto budgetToBudgetDto(Budget budget);

  Budget budgetDtoToBudget(BudgetDto budgetDto);
}
