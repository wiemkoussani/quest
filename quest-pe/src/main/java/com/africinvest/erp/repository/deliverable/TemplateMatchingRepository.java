package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.domain.deliverable.TemplateInstanceMatching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TemplateMatchingRepository extends CrudRepository<TemplateInstanceMatching, Long> {

  Page<TemplateInstanceMatching> findAll(Pageable pageable);

  TemplateInstanceMatching findTemplateInstanceMatchingByFirstTemplateAndSecondTemplate(
      TemplateInstance firstTemplateInstance, TemplateInstance secondTemplateInstance);

}
