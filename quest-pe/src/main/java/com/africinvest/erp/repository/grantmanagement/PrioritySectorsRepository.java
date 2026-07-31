package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.PrioritySectors;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PrioritySectorsRepository extends JpaRepository<PrioritySectors, Long> {


  Optional<PrioritySectors> findByBenefitGrantDecisionNumberAndBenefitName(String benefitDecisionNumber, GrantTypeEnum grantTypeEnum);

}
