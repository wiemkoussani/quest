package com.africinvest.erp.repository.mission;

import com.africinvest.erp.domain.mission.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.PagingAndSortingRepository;


public interface ExpenseRepository extends JpaRepository<Expense, Long>, PagingAndSortingRepository<Expense, Long> {

}
