package com.africinvest.erp.service.impl.Mission;

import com.africinvest.erp.converters.mappers.mission.ExpenseMapper;
import com.africinvest.erp.converters.mappers.mission.MissionMapper;
import com.africinvest.erp.domain.mission.Expense;
import com.africinvest.erp.domain.mission.Mission;
import com.africinvest.erp.dto.mission.ExpenseDto;
import com.africinvest.erp.dto.mission.MissionDto;
import com.africinvest.erp.enumerations.MissionRequestStatusEnum;
import com.africinvest.erp.repository.mission.ExpenseRepository;
import com.africinvest.erp.repository.mission.MissionRepository;
import com.africinvest.erp.service.Mission.IExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements IExpenseService {

  private final MissionRepository missionRepository;
  private final ExpenseRepository expenseRepository;
  private final ExpenseMapper expenseMapper;
  private final MissionMapper missionMapper;

  @Override
  public ExpenseDto saveExpense(ExpenseDto expenseDto, Long missionId) {
    Mission mission = missionRepository.findById(missionId).get();
    if (expenseDto.getId() != null) {
      mission.getExpenses().remove(expenseRepository.getReferenceById(expenseDto.getId()));
    }
    Expense expenseSaved = expenseRepository.save(expenseMapper.expenseDtoToExpense(expenseDto));
    mission.getExpenses().add(expenseSaved);
    missionRepository.save(mission);
    return (expenseMapper.expenseToExpenseDto(expenseSaved));
  }

  @Override
  public ExpenseDto validExpense(Long expenseId, MissionRequestStatusEnum status) {
    Expense expense = expenseRepository.findById(expenseId).get();
    expense.setStatus(MissionRequestStatusEnum.ACCEPTED);
    Expense expenseSaved = expenseRepository.save(expense);
    return (expenseMapper.expenseToExpenseDto(expenseSaved));

  }

  @Override
  public List<ExpenseDto> getExpensesByMissionId(Long missionId) {
    Mission mission = missionRepository.findById(missionId).get();
    List<ExpenseDto> expensesDto = new ArrayList<>();
    for (Expense expense : mission.getExpenses()) {
      expensesDto.add(expenseMapper.expenseToExpenseDto(expense));
    }
    return expensesDto;
  }

  public List<ExpenseDto> getAcceptedExpensesByMissionId(Long missionId) {
    Mission mission = missionRepository.findById(missionId).get();
    List<ExpenseDto> expensesDto = new ArrayList<>();
    for (Expense expense : mission.getExpenses()) {
      if (expense.getStatus() == MissionRequestStatusEnum.ACCEPTED) {
        expensesDto.add(expenseMapper.expenseToExpenseDto(expense));
      }
    }
    return expensesDto;
  }

  @Override
  public void deleteExpense(Long expenseId) {
    expenseRepository.deleteById(expenseId);
  }

  public Map<String, List<ExpenseDto>> getExpensesGroupedByCategory(Long missionId) {
    Mission mission = missionRepository.findById(missionId).orElse(null);

    return mission.getExpenses().stream()
        .filter(expense -> expense.getStatus()
            .equals(MissionRequestStatusEnum.ACCEPTED)) // Filter expenses by status
        .map(expenseMapper::expenseToExpenseDto)
        .collect(Collectors.groupingBy(
            expenseDto -> expenseDto.getCategory().getValue(),
            Collectors.toList()
        ));
  }

  @Override
  @Transactional
  public MissionDto saveExpensesByMission(List<ExpenseDto> expensesDtos, Long id) {
    Mission mission = missionRepository.findById(id).get();
    List<Expense> expenses = new ArrayList<>();
    for (ExpenseDto expenseDto : expensesDtos) {
      Expense expense = expenseMapper.expenseDtoToExpense(expenseDto);
      expenses.add(expense);
    }
    expenseRepository.saveAll(expenses);
    mission.setExpenses(expenses);
    Mission missionSaved = missionRepository.save(mission);
    return missionMapper.missionToMissionDto(missionSaved);
  }

}
