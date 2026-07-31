package com.africinvest.migration.partitions.bloc35;

import com.africinvest.erp.domain.general.StaticCategory;
import com.africinvest.erp.repository.general.IStaticCategoryRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.erp.service.impl.grantmanagement.flyway.DatasFromExcelFile;
import com.africinvest.migration.SpringUtility;
import java.util.Set;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_210_0__fixEsgStaticCategoryLabel extends
    BaseJavaMigration {

  private final IStaticCategoryRepository staticCategoryRepository = SpringUtility.getBean(
      IStaticCategoryRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    //Simply adding space after ESG, because without it, the i18n will have a conflict and display
    //and will display [object object]
    Set<StaticCategory> esgCategories = staticCategoryRepository.findAllByValue("ESG");
    esgCategories.forEach(esgCategory -> {
      esgCategory.setValue("ESG ");
    });


  }

}
