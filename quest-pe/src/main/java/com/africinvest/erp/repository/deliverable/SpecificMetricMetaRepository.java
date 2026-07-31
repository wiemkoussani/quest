package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.SpecificMetricMeta;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface SpecificMetricMetaRepository extends CrudRepository<SpecificMetricMeta, Long>,
    RevisionRepository<SpecificMetricMeta, Long, Integer> {

  SpecificMetricMeta findBySpecificTemplateName(String templateName);

  SpecificMetricMeta findBySpecificTemplate_Id(Long id);


}
