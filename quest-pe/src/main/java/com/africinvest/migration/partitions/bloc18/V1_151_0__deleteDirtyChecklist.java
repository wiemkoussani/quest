package com.africinvest.migration.partitions.bloc18;

import com.africinvest.erp.repository.workflow.CustomChecklistRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.core.env.Environment;

public class V1_151_0__deleteDirtyChecklist extends BaseJavaMigration {

  private final CustomChecklistRepository customChecklistRepository = SpringUtility.getBean(
      CustomChecklistRepository.class);

  private final Environment env = SpringUtility.getBean(Environment.class);

  @Override
  public void migrate(Context context) throws Exception {
    if ("mcp".equals(env.getProperty("application.client"))) {
      customChecklistRepository.deleteCustomChecklistHavingEmptyChecklistInstanceList();
    }
  }

}
