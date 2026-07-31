package com.africinvest.erp.listeners;

import com.africinvest.erp.service.flyway.IFlywayService;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FlywayMigration implements SmartInitializingSingleton {

  @Qualifier("flywayService")
  private IFlywayService flywayService;

  @Qualifier("flywayAuditService")
  private IFlywayService flywayAuditService;

  @Value("${spring.jpa.properties.hibernate.integration.envers.enabled}")
  private boolean IS_ENABLED_ENVERS;

  public FlywayMigration(
      @Qualifier("flywayService") IFlywayService flywayService,
      @Qualifier("flywayAuditService") IFlywayService flywayAuditService) {
    this.flywayService = flywayService;
    this.flywayAuditService = flywayAuditService;
  }

  @Override
  public void afterSingletonsInstantiated() {
    this.executeMigrationAfterStartup();
  }

  public void executeMigrationAfterStartup() {
    System.out.println("Running Flyway migration after startup...");

    List<String> locations =
        Arrays.asList(
            "bloc1_1,",
            "bloc1_2,",
            "bloc1_3,",
            "bloc1_4,",
            "bloc1_5,",
            "bloc1_6,",
            "bloc1_7,",
            "bloc1_8,",
            "bloc1_9,",
            "bloc2_1,",
            "bloc2_2,",
            "bloc3,",
            "bloc4,",
            "bloc5_1,",
            "bloc5_2,",
            "bloc6_1,",
            "bloc6_2,",
            "bloc7_1,",
            "bloc7_2,",
            "bloc7_3,",
            "bloc7_4,",
            "bloc8,",
            "bloc9_1,",
            "bloc9_2,",
            "bloc9_3,",
            "bloc9_4,",
            "bloc10_1,",
            "bloc10_2,",
            "bloc10_3,",
            "bloc10_4,",
            "bloc10_5,",
            "bloc11,",
            "bloc12,",
            "bloc13,",
            "bloc14,",
            "bloc15,",
            "bloc16,",
            "bloc17,",
            "bloc18,",
            "bloc19,",
            "bloc20,",
            "bloc21,",
            "bloc22,",
            "bloc23,",
            "bloc24,",
            "bloc25,",
            "bloc26,",
            "bloc27,",
            "bloc27_2,",
            "bloc28,",
            "bloc29,",
            "bloc30,",
            "bloc31,",
            "bloc32,",
            "bloc33,",
            "bloc34,",
            "bloc35,",
            "bloc36,",
            "bloc37,",
            "bloc38,",
            "bloc39,",
            "bloc40,",
            "bloc41,",
            "bloc42,",
            "bloc43,",
            "bloc44,",
            "bloc45,",
            "bloc46,",
            "bloc47,",
            "bloc48,",
            "bloc49,",
            "bloc50,",
            "bloc51,",
            "bloc52,",
            "bloc53,",
            "bloc54,",
            "bloc55,",
            "bloc56,",
            "bloc57,",
            "bloc58,",
            "bloc59,",
            "bloc60,",
            "bloc61,",
            "bloc62,",
            "bloc63,",
            "bloc64,",
            "bloc65,",
            "bloc66,",
            "bloc67,",
            "bloc68,",
            "bloc69,",
            "bloc70,",
            "bloc71,",
            "bloc72,",
            "bloc73,",
            "bloc74,",
            "bloc75,",
            "bloc76,",
            "bloc77,",
            "bloc78,",
            "bloc79,",
            "bloc80,",
            "bloc81,",
            "bloc82,",
            "bloc83,",
            "bloc84,",
            "bloc85,",
            "bloc86,",
            "bloc87,",
            "bloc88,",
            "bloc89,",
            "bloc90,",
            "bloc91,",
            "bloc92,",
            "bloc93,",
            "bloc94,",
            "bloc95,",
            "bloc96,",
            "bloc97,",
            "bloc98,",
            "bloc99,",
            "bloc100,",
            "bloc101,",
            "bloc102,",
            "bloc103,",
            "bloc104,",
            "bloc105,",
            "bloc106,",
            "bloc107,",
            "bloc108,",
            "bloc109,",
            "bloc110,",
            "bloc111,",
            "bloc112,",
            "bloc113,",
            "bloc114,",
            "bloc115,",
            "bloc116,",
            "bloc117,",
            "bloc118,",
            "bloc119,",
            "bloc120,",
            "bloc121,",
            "bloc122");

    StringBuilder locationsPath = new StringBuilder();
    locations.stream()
        .forEach(
            location -> {
              locationsPath.append("classpath:com/africinvest/migration/partitions/" + location);
              flywayService.executeMigration(locationsPath);
            });
    if (IS_ENABLED_ENVERS) {
      this.executeAuditMigrations();
    }
  }

  public void executeAuditMigrations() {
    List<String> locations =
        Arrays.asList(
            "bloc1,",
            "bloc2,",
            "bloc3,",
            "bloc4,",
            "bloc5"
        );
    StringBuilder locationsPath = new StringBuilder();
    locations.stream()
        .forEach(
            location -> {
              locationsPath.append("classpath:com/africinvest/migration/audit/" + location);
              flywayAuditService.executeMigration(locationsPath);
            });
    this.flywayAuditService.closeConnection();
  }

}
