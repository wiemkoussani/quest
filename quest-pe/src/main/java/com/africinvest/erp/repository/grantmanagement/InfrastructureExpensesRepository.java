package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.InfrastructureExpenses;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InfrastructureExpensesRepository extends JpaRepository<InfrastructureExpenses, Long> {
}
