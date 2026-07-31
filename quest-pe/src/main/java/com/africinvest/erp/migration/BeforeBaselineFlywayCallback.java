package com.africinvest.erp.migration;

import org.flywaydb.core.api.callback.Callback;
import org.flywaydb.core.api.callback.Context;
import org.flywaydb.core.api.callback.Event;
import org.flywaydb.core.api.logging.Log;
import org.flywaydb.core.api.logging.LogFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

public class BeforeBaselineFlywayCallback implements Callback {

  private static final Log LOG = LogFactory.getLog(BeforeBaselineFlywayCallback.class);

  @Override
  public boolean supports(Event event, Context context) {
    return event == Event.BEFORE_BASELINE;
  }

  @Override
  public boolean canHandleInTransaction(Event event, Context context) {
    return true;
  }

  @Override
  public void handle(Event event, Context context) {
    LOG.warn("Handling initialization scripts before Flyway migration!!!");
    ResourceDatabasePopulator populate = new ResourceDatabasePopulator();
    populate.addScripts(
        new ClassPathResource("database_initialize/sequence_tables_init_script(1).sql"),
        new ClassPathResource("database_initialize/user_roles_operations_init_script(2).sql"),
        new ClassPathResource("database_initialize/workflow_init_script(3).sql"),
        new ClassPathResource("database_initialize/overview_fields_init_script(4).sql"),
        new ClassPathResource("database_initialize/parameters_init_script(5).sql"),
        new ClassPathResource("database_initialize/custom_fields_init_script(6).sql")
    );
    populate.setSeparator(";");
    populate.execute(context.getConfiguration().getDataSource());
  }

  @Override
  public String getCallbackName() {
    return BeforeBaselineFlywayCallback.class.getSimpleName();
  }
}
