package com.africinvest.erp.controller.mission;

import com.africinvest.erp.dto.mission.ExpenseDto;
import com.africinvest.erp.dto.mission.MissionDto;
import com.africinvest.erp.enumerations.MissionRequestStatusEnum;
import com.africinvest.erp.service.Mission.IExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/expenses")
public class ExpenseController {

  private final IExpenseService expenseService;


  @PostMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<ExpenseDto> postExpense(@RequestBody ExpenseDto expense,
                                                @PathVariable Long id) {
    ResponseEntity<ExpenseDto> expenseDto = null;
    if (id != null) {
      expenseDto = new ResponseEntity<>(expenseService.saveExpense(expense, id),
          HttpStatus.CREATED);
    }
    return expenseDto;
  }

  @PostMapping(value = "/{expenseId:^[0-9]*$}/validate")
  public ResponseEntity<ExpenseDto> validExpense(@RequestBody MissionRequestStatusEnum status,
                                                 @PathVariable Long expenseId) {
    return new ResponseEntity<>(
        expenseService.validExpense(expenseId, status), HttpStatus.CREATED);

  }

  @DeleteMapping(value = "/{id}")
  public void deleteExpense(@PathVariable Long id) {
    expenseService.deleteExpense(id);
  }

  @GetMapping(value = "/missions/{id}")
  public ResponseEntity<List<ExpenseDto>> getExpensesByMissionId(@PathVariable Long id) {
    return new ResponseEntity<>(expenseService.getExpensesByMissionId(id), HttpStatus.OK);
  }

  @GetMapping(value = "/missions/{id}/grouped")
  public ResponseEntity<Map<String, List<ExpenseDto>>> getGroupedExpenses(@PathVariable Long id) {
    return new ResponseEntity<>(
        expenseService.getExpensesGroupedByCategory(id), HttpStatus.CREATED);

  }

  @PostMapping(value = "/missions/{id:^[0-9]*$}")
  public ResponseEntity<MissionDto> addExpensesListByMission(@RequestBody List<ExpenseDto> expensesDtos, @PathVariable Long id) {
    ResponseEntity<MissionDto> missionDto = null;
    if (id != null) {
      missionDto = new ResponseEntity<>(expenseService.saveExpensesByMission(expensesDtos, id), HttpStatus.CREATED);
    }
    return missionDto;
  }

}
