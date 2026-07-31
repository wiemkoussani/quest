package com.africinvest.erp.converters.mappers.mission;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.mission.Expense;
import com.africinvest.erp.dto.mission.ExpenseDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class, DocumentMapper.class})
public interface ExpenseMapper {
  ExpenseDto expenseToExpenseDto(Expense expense);

  Expense expenseDtoToExpense(ExpenseDto expenseDto);
}
