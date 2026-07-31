package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.mission.Expense;
import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
@Setter
@Getter
public class ExpenseTask extends Task {
    @OneToOne
    private Expense expense;
    @ManyToOne
    private AIUser concernedUser;
    @Column(name = "seen", columnDefinition = "boolean default false")
    private boolean seen = false;

    public ExpenseTask(Expense expense, AIUser concernedUser) {
        this.expense = expense;
        this.concernedUser = concernedUser;
    }

    public ExpenseTask() {
    }
}
