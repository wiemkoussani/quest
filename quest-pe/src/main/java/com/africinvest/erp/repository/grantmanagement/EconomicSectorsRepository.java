package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.EconomicSectors;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EconomicSectorsRepository extends JpaRepository<EconomicSectors, Long> {

  Optional<EconomicSectors> findByBenefitGrantDecisionNumberAndBenefitName(String benefitDecisionNumber, GrantTypeEnum grantTypeEnum);

}
