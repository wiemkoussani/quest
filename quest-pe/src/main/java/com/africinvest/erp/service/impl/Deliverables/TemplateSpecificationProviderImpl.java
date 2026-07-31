package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.Deliverables.ITemplateSpecificationProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class TemplateSpecificationProviderImpl implements ITemplateSpecificationProvider {
  @Override
  public Specification<Template> getTemplateFromSpecification(SpecificationConfig specificationConfig, AIUser... user) {
    specificationConfig.setSearchFields(
        Arrays.asList(
            "name",
            "categoryParam.value",
            "description"));

    Specification<Template> specification = Specification.where(new EntitySpecification<Template>(specificationConfig));

    return specification;
  }
}
