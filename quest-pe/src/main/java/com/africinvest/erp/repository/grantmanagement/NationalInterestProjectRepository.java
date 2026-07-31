package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.EconomicSectors;
import com.africinvest.erp.domain.grantManagement.NationalInterestProject;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NationalInterestProjectRepository extends JpaRepository<NationalInterestProject, Long> {
  Optional<NationalInterestProject> findByBenefitGrantDecisionNumberAndBenefitName(String benefitDecisionNumber, GrantTypeEnum grantTypeEnum);

}
