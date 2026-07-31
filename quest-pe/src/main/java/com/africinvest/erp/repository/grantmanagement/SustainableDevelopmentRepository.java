package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.SustainableDevelopment;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SustainableDevelopmentRepository extends JpaRepository<SustainableDevelopment, Long> {
  Optional<SustainableDevelopment> findByBenefitGrantDecisionNumberAndBenefitName(String benefitGrantDecisionNumber, GrantTypeEnum grantTypeEnum);
}
