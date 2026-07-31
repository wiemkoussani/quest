package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.FinancialPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FinancialPlanRepository extends JpaRepository<FinancialPlan, Long> {
}
