package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface TemplateInstanceRepository extends CrudRepository<TemplateInstance, Long> {

  TemplateInstance findFirstByTemplateIdOrderByCreationTimeDesc(Long templateId);

  TemplateInstance findFirstByTemplateNameOrderByCreationTimeDesc(String templateName);

  List<TemplateInstance> findByTemplateId(Long templateId);

  boolean existsByTemplate(Template template);

  @Query("select distinct templateInstance.template from TemplateInstance as templateInstance")
  List<Template> findAllNonEmptyTemplates();

  boolean existsByRepresentationContains(String subString);

  @Modifying
  @NativeQuery("update template_instance templateInstance set representation = REPLACE(representation, ?1, ?2)")
  void replaceIdentifierInAllTemplateInstance(String old, String recent);

}
