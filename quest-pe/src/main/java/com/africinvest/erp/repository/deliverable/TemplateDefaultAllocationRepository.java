package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.TemplateDefaultAllocation;
import com.africinvest.erp.domain.parameter.Parameter;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TemplateDefaultAllocationRepository extends
    CrudRepository<TemplateDefaultAllocation, Long> {

  TemplateDefaultAllocation findFirstByCategoryParam(Parameter category);

  @Modifying
  @NativeQuery("delete from template_default_allocation__custom_affectation_templates where customAffectationTemplates_id = ?1")
  void dissociateByTemplateId(Long templateId);
}
