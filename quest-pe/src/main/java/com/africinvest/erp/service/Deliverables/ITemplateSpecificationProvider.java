package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.userManagement.AIUser;
import org.springframework.data.jpa.domain.Specification;

public interface ITemplateSpecificationProvider {
  Specification<Template> getTemplateFromSpecification(
      SpecificationConfig specificationConfig, AIUser... user);
}
