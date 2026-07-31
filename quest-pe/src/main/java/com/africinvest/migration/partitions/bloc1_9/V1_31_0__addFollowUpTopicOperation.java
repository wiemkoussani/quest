package com.africinvest.migration.partitions.bloc1_9;

import java.sql.Statement;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_31_0__addFollowUpTopicOperation extends BaseJavaMigration {

  public void migrate(Context context) throws Exception {
    try (Statement alter = context.getConnection().createStatement()) {
      alter.execute(
          """
          insert into operations
          values ((select max(o.id) from operations as o) + 1, 'showCommitteeFollowUpTopic')""");
    }
  }
}
