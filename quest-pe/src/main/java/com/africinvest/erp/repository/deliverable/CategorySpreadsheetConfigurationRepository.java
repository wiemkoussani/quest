package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.CategorySpreadsheetConfiguration;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;

public interface CategorySpreadsheetConfigurationRepository extends
    CrudRepository<CategorySpreadsheetConfiguration, Long> {

  @Modifying
  @NativeQuery("delete from category_spreadsheet_configuration__custom_affectation_templates where customAffectationTemplates_id = ?1")
  void dissociateByTemplateId(Long templateId);
}
