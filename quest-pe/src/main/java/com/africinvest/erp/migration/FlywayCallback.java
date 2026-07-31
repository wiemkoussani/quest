package com.africinvest.erp.migration;


import org.flywaydb.core.api.callback.Callback;
import org.flywaydb.core.api.callback.Context;
import org.flywaydb.core.api.callback.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

public class FlywayCallback implements Callback {
  private final Logger logger = LoggerFactory.getLogger(
          "FlywayCallback");
  @Override
  public boolean supports(Event event, Context context) {
    return event == Event.AFTER_EACH_MIGRATE;
  }

  @Override
  public boolean canHandleInTransaction(Event event, Context context) {
    return true;
  }

  @Transactional
  @Override
  public void handle(Event event, Context context) {

    if (event == Event.AFTER_EACH_MIGRATE) {
      logger.info(
          "****** AFTER_EACH_MIGRATE(version) "
              + context.getMigrationInfo().getVersion());
    }
  }

  @Override
  public String getCallbackName() {
    return FlywayCallback.class.getSimpleName();
  }
}
