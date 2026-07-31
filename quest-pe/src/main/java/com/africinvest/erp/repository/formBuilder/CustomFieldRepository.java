package com.africinvest.erp.repository.formBuilder;

import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface CustomFieldRepository extends JpaRepository<CustomField, Long> {

  //@Query(value = "select customField from CustomField as customField where customField.relatedOverviewField.id in ?1")
  List<CustomField> findByRelatedOverviewField_IdIn(List<Long> ids);

  @EntityGraph(attributePaths = {"options", "relatedTo"})
  List<CustomField> findByParentFieldSetCustomFormEntityScopeIn(
      List<SubModuleScopeEnum> subModuleScopeEnums);

  @Modifying
  @Query("delete from CustomField c where c.id in ?1")
  void deleteByIdIn(Set<Long> ids);
}
