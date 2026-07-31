package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.TemplateGroup;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface TemplateGroupRepository extends CrudRepository<TemplateGroup, Long> {

  @Query(value = "select templateGroup from TemplateGroup as templateGroup where templateGroup.categoryParam.value = ?1")
  Page<TemplateGroup> findAllByCategory(Pageable pageable, String category);

  List<TemplateGroup> findAll();

  boolean existsByName(String name);

  @Modifying
  @NativeQuery("delete from template_group__templates where templates_id = ?1")
  void dissociateByTemplateId(Long templateId);
}
