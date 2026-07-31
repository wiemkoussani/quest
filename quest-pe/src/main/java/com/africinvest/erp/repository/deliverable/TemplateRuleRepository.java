package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.TemplateRule;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;

public interface TemplateRuleRepository extends CrudRepository<TemplateRule, Long> {

  List<TemplateRule> findAllByCategoryParam(Parameter category);

  List<TemplateRule> findAll();

  @Modifying
  @NativeQuery("delete from template_rule__companies where companies_id =?1")
  void deleteTemplateRuleCompanyByCompanyId(Long id);

  @Modifying
  @NativeQuery("delete from template_rule__templates where templates_id =?1")
  void deleteTemplateRuleCompanyByTemplateId(Long id);
}
