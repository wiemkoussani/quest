package com.africinvest.erp.repository.formBuilder;

import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomFieldValueRepository extends JpaRepository<CustomFieldValue, Long> {

  @Modifying
  @Query("delete from CustomFieldValue c where c.customField.id in :ids")
  void deleteAllByCustomField_IdIn(@Param("ids") Set<Long> ids);
}
