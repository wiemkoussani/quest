package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.TemplateData;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface TemplateDataRepository extends CrudRepository<TemplateData, Long>,
    RevisionRepository<TemplateData, Long, Integer> {

  List<TemplateData> findAllByTemplateInstanceIn(List<TemplateInstance> instances);
}
