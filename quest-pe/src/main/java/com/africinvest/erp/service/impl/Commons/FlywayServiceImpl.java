package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.migration.BeforeBaselineFlywayCallback;
import com.africinvest.erp.migration.FlywayCallback;
import com.africinvest.erp.service.flyway.IFlywayService;
import jakarta.transaction.Transactional;
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;
import lombok.AllArgsConstructor;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.stereotype.Service;

@Service
@Qualifier("flywayService")
@AllArgsConstructor
@DependsOnDatabaseInitialization
public class FlywayServiceImpl implements IFlywayService {


  @Value("${spring.jpa.properties.org.hibernate.envers.default_catalog}")
  private final String auditDatabase;

  private DataSource dataSource;

  @Value("${db-initialization.start-flyway-from-start:true}")
  private boolean START_MIGRATION_FROM_START;

  @Transactional
  public void executeMigration(StringBuilder locations) {
    String baselineVersion = START_MIGRATION_FROM_START
        ? "0.0" // Start from the very 1st migration.
        : "1.170.1"; // Ignore all migrations before version "V1.170.1" !

    String[] split = locations.toString().split(",");

    Map<String, String> placeholders = new HashMap<>();
    placeholders.put("auditDatabase", auditDatabase);

    Flyway flyway = Flyway.configure().baselineOnMigrate(true)
        .baselineVersion(baselineVersion)
        .locations(split)
        .placeholders(placeholders)
        .dataSource(dataSource)
        .callbacks(new BeforeBaselineFlywayCallback(), new FlywayCallback()).load();
    flyway.migrate();
    System.out.println("------------ Migration Done ----------------");
  }

  @Override
  public void closeConnection() {
  }
}
