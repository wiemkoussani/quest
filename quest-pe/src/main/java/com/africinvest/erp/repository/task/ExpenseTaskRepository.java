package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.ExpenseTask;
import com.africinvest.erp.domain.task.MissionTask;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ExpenseTaskRepository extends CrudRepository<ExpenseTask, Long>,
        JpaSpecificationExecutor<ExpenseTask> {
    @Query("select task from  ExpenseTask as task where task.concernedUser.id = ?1 ")
    List<ExpenseTask> findByUser(Long userId);
    @Query("select task from  ExpenseTask as task where task.expense.id = ?1 ")
    ExpenseTask findByExpense(Long expenseId);
}
