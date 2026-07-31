package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.List;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TemplateRepository extends CrudRepository<Template, Long>, JpaSpecificationExecutor<Template>,
    RevisionRepository<Template, Long, Integer> {

  Template findFirstByName(String templateName);

  List<Template> findAllBySpecificMetricMetaIsNull();

  public int countByName(String templateName);

  List<Template> findByCategoryParamAndSpecificMetricMetaIsNull(Parameter categoryParam);

  List<Template> findByCategoryParamValueAndSpecificMetricMetaIsNull(String category);

  @NativeQuery(
      "select (case when (select count(template_id) from rule_id_associated_template  where template_id =?1) >= 1 then 1 else 0 end) or "
          + " (case when (select count(TEMPLATE_ID) from METRIC_CONFIGURATION_TEMPLATES where TEMPLATE_ID =?1) >=1 then 1 else 0 end) or"
          + "(case when (select count(id) from template_instance_matching  where firstTemplate_id in (select id from template_instance where template_id = ?1)  or  secondTemplate_id in (select id from template_instance where template_id = ?1) ) >=1 then 1 else 0 end) or"
          + "(case when (select count(id) from metric_template_instance where templateInstance_id in (select id from template_instance where template_id = ?1)) >= 1 then 1 else 0 end)")
  int verifyRelatedMetricTemplateInstance(Long templateId);

  List<Template> findAllByIdIn(List<Long> idList);
}
