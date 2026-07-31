package com.africinvest.migration.partitions.bloc49;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_271_0__removeContactOwnersDynamicLinksOfTypeContact extends BaseJavaMigration {

  //Moved to V1_336_0
  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
  }

}
