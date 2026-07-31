package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.deliverable.MetricRule;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface MetricRuleRepository extends CrudRepository<MetricRule, Long> {

  List<MetricRule> findAll();

  @Query("SELECT rule FROM MetricRule as rule where (?1  IN elements(rule.includedCompanies) and ?1  NOT IN elements(rule.excludedCompanies))")
  List<MetricRule> findAllWithIncludedCompanyAndNotExcluded(AfricinvestEntitySummary company);

  @Query("SELECT rule FROM MetricRule as rule where ?1  NOT IN elements(rule.excludedCompanies)")
  List<MetricRule> findByExcludedCompaniesNotContaining(AfricinvestEntitySummary company);

  @Query("SELECT rule FROM MetricRule as rule where ?1 in elements(rule.includedCompanies) AND ?1 NOT IN elements(rule.excludedCompanies)")
  List<MetricRule> findAllNoProfilesCompanyRules(AfricinvestEntitySummary company);

  @Modifying
  @NativeQuery("delete from rule_id_associated_template where template_id = ?1")
  void dissociateByTemplateId(Long templateId);

}
