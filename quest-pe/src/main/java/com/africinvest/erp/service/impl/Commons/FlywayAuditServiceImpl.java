package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.migration.FlywayCallback;
import com.africinvest.erp.service.flyway.IFlywayService;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.stereotype.Service;

@Service
@Qualifier("flywayAuditService")
@AllArgsConstructor
@DependsOnDatabaseInitialization
public class FlywayAuditServiceImpl implements IFlywayService {

  @Value("${spring.datasource.username}")
  private final String username;
  @Value("${spring.datasource.password}")
  private final String password;
  @Value("${spring.datasource.driver-class-name}")
  private final String driverClassName;
  @Value("${audit.datasource}")
  private final String auditUrl;

  private HikariDataSource dataSource;

  @PostConstruct
  public void initAuditDataSource(
  ) {
    HikariConfig config = new HikariConfig();
    config.setUsername(username);
    config.setPassword(password);
    config.setDriverClassName(driverClassName);
    config.setJdbcUrl(auditUrl);
    dataSource = new HikariDataSource(config);
  }

  @Transactional
  public void executeMigration(StringBuilder locations) {

    String[] split = locations.toString().split(",");

    Flyway flyway = Flyway.configure().baselineOnMigrate(true)
        .locations(split)
        .dataSource(dataSource)
        .callbacks(new FlywayCallback()).load();
    flyway.migrate();
    System.out.println("------------ Migration Done ----------------");
  }

  @Override
  public void closeConnection() {
    if (this.dataSource != null && !this.dataSource.isClosed()) {
      this.dataSource.close();
    }

  }


}
