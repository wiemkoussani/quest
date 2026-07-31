package com.africinvest.migration.partitions.bloc21;

import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.migration.SpringUtility;
import java.sql.Statement;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_159_0__setOldCommitteeMeetingDealIdAndCompanyIdNull extends BaseJavaMigration {

  private final IUserManagementService userManagementService = SpringUtility.getBean(
      IUserManagementService.class);

  public void migrate(Context context) throws Exception {
    String client = userManagementService.getClient();
    if (client.equals("iandp")) {
      try (Statement alter = context.getConnection().createStatement()) {
        alter.execute(
            """
            update CommitteeMeeting\s
            set deal_id =null
            where  deal_id is not null;\
            """);

        alter.execute(
            """
            update CommitteeMeeting\s
            set company_id =null
            where  company_id is not null;\
            """);

      }
    }
  }
}
