package com.africinvest.erp.repository.complianceRule;

import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplianceRuleRepository extends
    JpaRepository<ComplianceRule, Long>,
    JpaSpecificationExecutor<ComplianceRule> {

  Page<ComplianceRule> findByIsSubRuleIsFalseAndLabelLikeAndScopeClassPath(
      String partialName, String classPath, Pageable pageable);


  Page<ComplianceRule> findByIsSubRuleIsFalseAndLabelLikeAndScopeId(String partialName,
      Long scopeId, Pageable pageable);

  @Query("select cr.id from ComplianceRule cr , ComplianceAlert ca where cr.id=ca.rule.id")
  Set<Long> getNonDeletableComplianceRuleIds();


  @Query("select (count(cr) = 0) from ComplianceRule cr , ComplianceAlert ca where cr.id = ?1 and  cr.id=ca.rule.id")
  boolean canDelete(Long ruleId);

  List<ComplianceRule> findByIsSubRuleIsFalseAndLabelLikeAndScopeClassPath(String label, String classPath);

  Optional<ComplianceRule> findByLabel(String label);
}