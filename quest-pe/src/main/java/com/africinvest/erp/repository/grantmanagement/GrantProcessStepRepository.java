package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.GrantProcessStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GrantProcessStepRepository extends JpaRepository<GrantProcessStep, Long> {
}
