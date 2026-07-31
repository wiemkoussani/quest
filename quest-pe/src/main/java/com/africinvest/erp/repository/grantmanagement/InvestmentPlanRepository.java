package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.InvestmentPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvestmentPlanRepository extends JpaRepository<InvestmentPlan, Long> {
}
