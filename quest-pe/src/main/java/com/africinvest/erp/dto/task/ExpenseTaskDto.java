package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.task.ExpenseTask;
import com.africinvest.erp.dto.mission.ExpenseDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.service.Commons.TaskBuilder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExpenseTaskDto extends TaskDto implements TaskBuilder<ExpenseTask, ExpenseTaskDto> {

  private ExpenseDto expenseDto;

  private AIUserDto concernedUser;
}
