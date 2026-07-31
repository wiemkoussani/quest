package com.africinvest.erp.migration;

import org.flywaydb.core.api.callback.BaseCallback;
import org.flywaydb.core.api.callback.Context;
import org.flywaydb.core.api.callback.Event;

public class CustomLoggingCallback extends BaseCallback {

  private String callbackName = "";

  @Override
  public boolean supports(Event event, Context context) {
    // This callback will handle multiple events
    return event == Event.BEFORE_MIGRATE ||
        event == Event.AFTER_MIGRATE ||
        event == Event.BEFORE_EACH_MIGRATE ||
        event == Event.AFTER_EACH_MIGRATE;
  }

  @Override
  public boolean canHandleInTransaction(Event event, Context context) {
    return true;
  }

  @Override
  public void handle(Event event, Context context) {
//    String[] split = context.getConfiguration().getLocations()[0].toString().split(",");
    switch (event) {
      case BEFORE_MIGRATE:
        System.out.println("Starting the migration process of bloc: " + callbackName);
      case AFTER_MIGRATE:
        System.out.println("Migration process completed for bloc: " + callbackName);
        break;
      case BEFORE_EACH_MIGRATE:
        System.out.println("Starting migration of script: " + context.getMigrationInfo().getScript());
        break;
      case AFTER_EACH_MIGRATE:
        if (context.getMigrationInfo() != null) {
          System.out.println("Script: " + context.getMigrationInfo().getScript());
          System.out.println("Version: " + context.getMigrationInfo().getVersion());
          System.out.println("Description: " + context.getMigrationInfo().getDescription());
        }
        break;
      default: {
        System.out.println("Unhandled event: " + event);
        break;
      }
    }
  }

  @Override
  public String getCallbackName() {
    return "DetailedLoggingCallback";
  }

  public CustomLoggingCallback(String callbackName) {
    this.callbackName = callbackName;
  }

}
