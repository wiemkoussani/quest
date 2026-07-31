package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.task.ExpenseTask;
import com.africinvest.erp.domain.task.MissionTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExpenseTaskWrapper {
    private ExpenseTask expenseTask;
    private AIUser concernedUser;

    public ExpenseTaskWrapper(ExpenseTask expenseTask, AIUser concernedUser) {
        this.expenseTask = expenseTask;
        this.concernedUser = concernedUser;
    }


}
