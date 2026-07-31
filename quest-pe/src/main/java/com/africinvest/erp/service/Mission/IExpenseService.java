package com.africinvest.erp.service.Mission;

import com.africinvest.erp.dto.mission.ExpenseDto;
import com.africinvest.erp.dto.mission.MissionDto;
import com.africinvest.erp.enumerations.MissionRequestStatusEnum;
import java.util.List;
import java.util.Map;


public interface IExpenseService {

  ExpenseDto saveExpense(ExpenseDto expenseDto, Long missionId);

  ExpenseDto validExpense(Long expenseId, MissionRequestStatusEnum status);

  List<ExpenseDto> getExpensesByMissionId(Long missionId);

  MissionDto saveExpensesByMission(List<ExpenseDto> expensesDtos, Long id);

  void deleteExpense(Long expenseId);

  Map<String, List<ExpenseDto>> getExpensesGroupedByCategory(Long missionId);

}
