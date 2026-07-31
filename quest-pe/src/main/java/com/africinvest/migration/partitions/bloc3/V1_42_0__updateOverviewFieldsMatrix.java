package com.africinvest.migration.partitions.bloc3;

import java.sql.Statement;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_42_0__updateOverviewFieldsMatrix extends BaseJavaMigration {

  public void migrate(Context context) throws Exception {
    try (Statement alter = context.getConnection().createStatement()) {
      alter.execute(
          """
          update OverviewFields
          set label="multiple EBITDA"
          where id = 52;\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.multipleEbitda'
          where label = "multiple EBITDA";\
          """);

      alter.execute(
          """
          update OverviewFields
          set relatedFieldSetEnum =10
          where label = "multiple EBITDA";\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.femaleLed'
          where label like "%female led%";\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.youthLed'
          where label like "%youth led%";\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticIcApproval'
          where label = "Equity (in FCY)";\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticIcApproval'
          where label = "Quasi-Equity (in FCY)";\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticIcApproval'
          where label = "Equity (in LCY)";\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticIcApproval'
          where label = "Quasi-Equity (in LCY)";\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticIcApproval'
          where label = "Total (in FCY)";\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticIcApproval'
          where label = "Total (in LCY)";\
          """);
      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticIcApproval'
          where label = "IC Approval";\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticIcApproval'
          where label = "Date";\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticKeyDates'
          where label = "Year of start activity"
            and relatedFieldSetEnum = 13;\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticKeyDates'
          where label = "Year of identification"
            and relatedFieldSetEnum = 13;\
          """);
      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticKeyDates'
          where label = "Incorporation date"
            and relatedFieldSetEnum = 13;\
          """);

      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticKeyDates'
          where label = "Investment date"
            and relatedFieldSetEnum = 13;\
          """);
      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticKeyDates'
          where label = "InvestmentDate"
            and relatedFieldSetEnum = 13;\
          """);
      alter.execute(
          """
          update OverviewFields
          set visibilityKey ='dealCompanyDashboard.staticKeyDates'
          where label = "Expected Investment date"
            and relatedFieldSetEnum = 13;\
          """);
      alter.execute(
          """
          update OverviewFields
          set relatedFieldSetEnum =8
          where id = 40;\
          """);

    }
  }
}
