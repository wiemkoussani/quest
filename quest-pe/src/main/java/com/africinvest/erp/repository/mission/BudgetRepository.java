package com.africinvest.erp.repository.mission;

import com.africinvest.erp.domain.mission.Budget;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface BudgetRepository extends JpaRepository<Budget, Long>,
    PagingAndSortingRepository<Budget, Long>, JpaSpecificationExecutor<Budget> {

  Page<Budget> findAll(Specification<Budget> specification,
      Pageable pageable);
}
