package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.RegionalDevelopmentGrant;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RegionalDevelopmentGrantRepository extends JpaRepository<RegionalDevelopmentGrant, Long> {
  Optional<RegionalDevelopmentGrant> findByBenefitGrantDecisionNumberAndBenefitName(String benefitDecisionNumber, GrantTypeEnum grantTypeEnum);

  boolean existsByBenefitNameAndProjectId(GrantTypeEnum benefitName, Long projectId);
}

