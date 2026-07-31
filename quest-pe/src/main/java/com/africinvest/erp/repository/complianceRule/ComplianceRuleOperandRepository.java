package com.africinvest.erp.repository.complianceRule;

import com.africinvest.erp.domain.complianceRule.ComplianceRuleOperand;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplianceRuleOperandRepository extends
    JpaRepository<ComplianceRuleOperand, Long> {

  void deleteByIdNotInAndRuleId(List<Long> ids, Long ruleId);

  void deleteByFieldIdIn(Collection<Long> ids);

}