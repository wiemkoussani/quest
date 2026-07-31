package com.africinvest.app;

import com.africinvest.utils.constants.RegexConstants;
import java.sql.*;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

public class DatabaseMigrationValidator implements ApplicationContextInitializer<ConfigurableApplicationContext> {

  private static final Logger LOGGER = Logger.getLogger(DatabaseMigrationValidator.class.getName());
  private static final boolean GENERATE_TABLE_NAMING_FILES =
      Boolean.parseBoolean(System.getProperty("database.generateTableNamingFiles.enabled", "false"));

  public static final int DATABASE_GROUP = 3;

  private static final String ERROR_TEMPLATE = """
      
      
      ######################################################################
      ####################### APPLICATION IS DOWN ##########################
      #####################      Migrate your %s database Before!!  ########
      #####################     Enabled the flag :    ######################
      #########  -Ddatabase.generateTableNamingFiles.enabled=true ##########
      ######################################################################
      ######################################################################
      
      
      """;

  private static final String INCOMPLETE_MIGRATION_TEMPLATE = """
      
      
      ######################################################################
      ################        APPLICATION IS DOWN         ##################
      #########     Some migration steps are incomplete in %s database.  ##################
      ######################################################################
      ######################################################################
      
      
      """;

  @Override
  public void initialize(ConfigurableApplicationContext ctx) {


    Environment env = ctx.getEnvironment();

    boolean IS_ENABLED_ENVERS = Boolean.parseBoolean(env.getProperty("spring.jpa.properties.hibernate.integration.envers.enabled"));
    DatabaseConfig mainDbConfig = new DatabaseConfig(
        env.getProperty("spring.datasource.url"),
        env.getProperty("spring.datasource.username"),
        env.getProperty("spring.datasource.password"),
        env.getProperty("spring.datasource.driver-class-name"),
        "Main"
    );

    DatabaseConfig auditDbConfig = new DatabaseConfig(
        env.getProperty("audit.datasource"),
        mainDbConfig.username,
        mainDbConfig.password,
        mainDbConfig.driver,
        "Audit"
    );

    try {
      Class.forName(mainDbConfig.driver);
      if (!GENERATE_TABLE_NAMING_FILES) {
        validateDatabase(mainDbConfig);
        if (auditDbConfig.url != null && IS_ENABLED_ENVERS) {
          validateDatabase(auditDbConfig);
        }
      } else {
        checkPartialMigrations(mainDbConfig, extractDatabaseName(mainDbConfig.url));
        if (auditDbConfig.url != null && IS_ENABLED_ENVERS) {
          checkPartialMigrations(auditDbConfig, extractDatabaseName(auditDbConfig.url));
        }
      }

      LOGGER.info("Database migration checks passed for both main and audit databases.");
    } catch (ClassNotFoundException e) {
      LOGGER.severe("Database driver not found: " + mainDbConfig.driver);
      System.exit(1);
    }
  }

  private String extractDatabaseName(String databaseUrl) {
    if (databaseUrl == null || databaseUrl.isEmpty()) {
      LOGGER.warning("Database URL is not provided.");
      return "";
    }

    Pattern pattern = Pattern.compile(RegexConstants.JDBC_URL);
    Matcher matcher = pattern.matcher(databaseUrl);

    if (matcher.find()) {

      return matcher.group(DATABASE_GROUP);
    } else {
      LOGGER.warning("Database URL is not correctly formatted.");
      return "";
    }
  }

  private void checkPartialMigrations(DatabaseConfig dbConfig, String databaseName) {
    try (Connection conn = DriverManager.getConnection(dbConfig.url, dbConfig.username, dbConfig.password)) {

      String checkTableSql = "SELECT * FROM information_schema.tables WHERE TABLE_NAME = 'db_migration' AND TABLE_SCHEMA = ?";
      try (PreparedStatement checkTableStmt = conn.prepareStatement(checkTableSql)) {
        checkTableStmt.setString(1, databaseName);
        try (ResultSet existTrackingTable = checkTableStmt.executeQuery()) {

          if (existTrackingTable.next()) {
            try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT step_name FROM db_migration WHERE status = true")) {

              if (rs.next()) {
                LOGGER.severe("""
                    ########################################################################################
                    ####################### APPLICATION IS DOWN ############################################
                    ######### %s database already contains executed migrations #############################
                    ########################################################################################
                    ### You have enabled the flag -Ddatabase.generateTableNamingFiles.enabled=true #########
                    ### This flag is intended for generating table naming files **before**         #########
                    ### any database migration is applied.                                         #########
                    ########################################################################################
                    ### Since your database is already migrated, this operation is blocked.        #########
                    ########################################################################################
                    ### ➤ Please remove the flag or set it to false to proceed.                    ######### 
                    ########################################################################################
                    """.formatted(dbConfig.dbType));

                System.exit(1);
              }
            }
          }
        }
      }
    } catch (SQLException e) {
      LOGGER.severe("Failed to validate partial migrations in " + dbConfig.dbType + " database: " + e.getMessage());
      System.exit(1);
    }
  }


  private boolean migrationTableExists(Connection conn) throws SQLException {
    DatabaseMetaData meta = conn.getMetaData();
    try (ResultSet tables = meta.getTables(null, null, "db_migration", null)) {
      return tables.next();
    }
  }

  private void validateDatabase(DatabaseConfig dbConfig) {
    try {
      validateDatabaseMigration(dbConfig);
    } catch (SQLException e) {
      LOGGER.severe(ERROR_TEMPLATE.formatted(dbConfig.dbType));
      System.exit(1);
    }
  }

  private void validateDatabaseMigration(DatabaseConfig dbConfig) throws SQLException {
    try (Connection conn = DriverManager.getConnection(dbConfig.url, dbConfig.username, dbConfig.password)) {
      validateMigrationTableExists(conn, dbConfig);
      validateNoFailedMigrations(conn, dbConfig);
    }
  }

  private void validateMigrationTableExists(Connection conn, DatabaseConfig dbConfig) throws SQLException {
    DatabaseMetaData meta = conn.getMetaData();
    ResultSet tables = meta.getTables(null, null, "db_migration", null);

    if (!tables.next()) {
      throw new SQLException("Migration table not found for " + dbConfig.dbType + " database");
    }
  }

  private void validateNoFailedMigrations(Connection conn, DatabaseConfig dbConfig) throws SQLException {
    ResultSet rs = conn.createStatement().executeQuery(
        "SELECT step_name FROM db_migration WHERE status = false"
    );

    boolean hasFailures = false;
    while (rs.next()) {
      hasFailures = true;
      LOGGER.warning("Incomplete migration step in db_migration: " + rs.getString("step_name"));
    }

    if (hasFailures) {
      LOGGER.severe(INCOMPLETE_MIGRATION_TEMPLATE.formatted(dbConfig.dbType));
      System.exit(1);
    }
  }

  private static class DatabaseConfig {

    final String url;
    final String username;
    final String password;
    final String driver;
    final String dbType;

    DatabaseConfig(String url, String username, String password, String driver, String dbType) {
      this.url = url;
      this.username = username;
      this.password = password;
      this.driver = driver;
      this.dbType = dbType;
    }
  }
}