package com.africinvest.app;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.utils.constants.RegexConstants;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class DataBaseRenameScriptsExecutor {

  private static final Logger LOGGER = Logger.getLogger(DataBaseRenameScriptsExecutor.class.getName());

  private static final String BASE_DIR = "src/main/java/com/africinvest/migration/manual";
  private static final String MIGRATION_DIR = System.getProperty("migration.external.dir", BASE_DIR);
  private static final boolean GENERATE_TABLE_NAMING_FILES =
      Boolean.parseBoolean(System.getProperty("database.generateTableNamingFiles.enabled", "false"));


  private static final String BLOC1_MIGRATION = "/bloc1/migration/";
  private static final String BLOC2_MIGRATION = "/bloc2/migration/";
  private static final String BLOC3_MIGRATION = "/bloc3/migration/";

  public static final int HOSTNAME_GROUP = 1;
  public static final int PORT_GROUP = 2;
  public static final int DATABASE_GROUP = 3;

  public static final String DEFAULT_PORT = "3306";
  public static final String LOCALHOST_IP = "127.0.0.1";
  public static final String LOCALHOST = "localhost";

  private final ConfigurableApplicationContext context;

  @Value("${spring.profiles.active}")
  private String activeProfile;

  @Value("${spring.datasource.url}")
  private String databaseUrl;

  @Value("${spring.jpa.properties.org.hibernate.envers.default_catalog:#{null}}")
  private String auditDatabaseName;

  @Value("${spring.jpa.properties.hibernate.integration.envers.enabled}")
  private  boolean IS_ENABLED_ENVERS ;


  @Value("${spring.datasource.username}")
  private String username;

  @Value("${spring.datasource.password}")
  private String password;

  private String databaseName;
  private String databaseHost;
  private String databasePort;

  //sessionFactory : force hibernate initialisation database before lunch migration scripts
  public DataBaseRenameScriptsExecutor(ConfigurableApplicationContext context, SessionBean sessionFactory) {
    this.context = context;
  }

  @PostConstruct
  public void init() {
    if (!GENERATE_TABLE_NAMING_FILES) {
      return;
    }

    if (!IS_ENABLED_ENVERS) auditDatabaseName = null;

    extractDatabaseInfo();
    executeShellScript();

    Path initialisaionPath = Path.of(MIGRATION_DIR + BLOC1_MIGRATION);
    Path tablePath = Path.of(MIGRATION_DIR + BLOC2_MIGRATION);
    Path columnPath = Path.of(MIGRATION_DIR + BLOC3_MIGRATION);

    StringBuilder message = new StringBuilder("\n\n");

    message.append("######################################################################\n")
        .append("####################### APPLICATION IS DOWN ##########################\n")
        .append("#############  Generation of migration files is Completed!   #########\n")
        .append("#########      Migrate now your databases !!                ##########\n")
        .append("#########      To migrate just launch these commands:       ##########\n")
        .append("######################################################################\n")
        .append("######################################################################\n");

    message.append(buildMySQLCommand(databaseName, initialisaionPath.toAbsolutePath().toString(), "_script.sql"))
        .append(buildMySQLCommand(auditDatabaseName, initialisaionPath.toAbsolutePath().toString(), "_script.sql"))
        .append(buildMySQLCommand(databaseName, tablePath.toAbsolutePath().toString(), "_migration_script.sql"))
        .append(buildMySQLCommand(auditDatabaseName, tablePath.toAbsolutePath().toString(), "_migration_script.sql"))
        .append(buildMySQLCommand(databaseName, columnPath.toAbsolutePath().toString(), "_rename_columns.sql"))
        .append(buildMySQLCommand(auditDatabaseName, columnPath.toAbsolutePath().toString(), "_rename_columns.sql"));

    message.append("####################################################################\n")
        .append("####################################################################\n")
        .append("# Don't forget to remove 'generateTableNamingFiles' property from your configuration. #\n")
        .append("####################################################################\n");

    LOGGER.info(message.toString());

    SpringApplication.exit(context, () -> 0);
  }

  private String buildMySQLCommand(String dbName, String scriptPath, String fileSuffix) {
    return dbName != null ? "mysql -u%s -p%s -h %s -P %s -D %s <%s/%s%s%n".formatted(
        username, password, databaseHost, databasePort, dbName, scriptPath, dbName, fileSuffix
    ) : "";
  }

  private void extractDatabaseInfo() {
    if (databaseUrl == null || databaseUrl.isEmpty()) {
      LOGGER.warning("Database URL is not provided.");
      return;
    }

    Pattern pattern = Pattern.compile(RegexConstants.JDBC_URL);
    Matcher matcher = pattern.matcher(databaseUrl);

    if (matcher.find()) {
      databaseHost = LOCALHOST.equals(matcher.group(HOSTNAME_GROUP)) ? LOCALHOST_IP : matcher.group(HOSTNAME_GROUP);
      databasePort = matcher.group(PORT_GROUP) != null ? matcher.group(PORT_GROUP) : DEFAULT_PORT;
      databaseName = matcher.group(DATABASE_GROUP);
    } else {
      LOGGER.warning("Database URL is not correctly formatted.");
    }
  }

  private Path resolveScriptPath(String relativePath, boolean isDevMode) throws IOException {
    if (isDevMode) {
      return Path.of(BASE_DIR, relativePath);
    }

    String resourcePath = "scripts/" + relativePath;
    try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
      if (inputStream == null) {
        throw new FileNotFoundException("Resource not found: " + resourcePath);
      }

      Path tempFile = Files.createTempFile("migration_", "_" + new File(relativePath).getName());
      Files.copy(inputStream, tempFile, StandardCopyOption.REPLACE_EXISTING);
      tempFile.toFile().setExecutable(true);
      return tempFile;
    }
  }

  private void executeShellScript() {
    try {
      boolean isDevMode = "dev".equals(activeProfile);

      Path migrationScript = resolveScriptPath("bloc1/generationScripts/generateStepTrackingTable.sh", isDevMode);
      Path tableScript = resolveScriptPath("bloc2/generationScripts/renameTable.sh", isDevMode);
      Path tablesScript = resolveScriptPath("bloc2/generationScripts/renameDatabaseTables.sh", isDevMode);
      Path columnScript = resolveScriptPath("bloc3/generationScripts/renameColumn.sh", isDevMode);
      Path columnsScript = resolveScriptPath("bloc3/generationScripts/renameDatabaseColumns.sh", isDevMode);

      Path migrationPath = Path.of(MIGRATION_DIR);

      if (isValidDatabaseConfig()) {
        runMigrationScript(migrationScript, databaseName, migrationPath);
        runScript(tablesScript, databaseName, "bloc2/tablesList/tables_names.csv", tableScript, migrationPath);
        runScript(columnsScript, databaseName, "bloc3/columnsList/columns_names.csv", columnScript, migrationPath);
      }

      if (isValidAuditDatabaseConfig()) {
        runMigrationScript(migrationScript, auditDatabaseName, migrationPath);
        runScript(tablesScript, auditDatabaseName, "bloc2/tablesList/audit_tables_names.csv", tableScript, migrationPath);
        addExceptionalAuditColumnsToCSVFile("bloc3/columnsList/audit_columns_names.csv");
        runScript(columnsScript, auditDatabaseName, "bloc3/columnsList/audit_columns_names.csv", columnScript, migrationPath);
      }

      if (!isDevMode) {
        Files.deleteIfExists(tableScript);
        Files.deleteIfExists(tablesScript);
        Files.deleteIfExists(columnScript);
        Files.deleteIfExists(columnsScript);
      }

    } catch (IOException | InterruptedException e) {
      LOGGER.severe("Error executing shell script: " + e.getMessage());
    }
  }


  private void addExceptionalAuditColumnsToCSVFile(String csvFile) {
    Path csvPath = Path.of(MIGRATION_DIR, csvFile);
    writeToCSV(
        "ReachedArtifact_ProcessArtifactVersion, ReachedArtifact_ProcessArtifactVersion, ProcessInstanceReachedArtifact_id, process_instance_reached_artifact_id",
        csvPath.toAbsolutePath().toString());
  }

  private void writeToCSV(String line, String filePath) {
    File file = new File(filePath);
    try {
      List<String> existingLines = file.exists() ? Files.readAllLines(file.toPath()) : new ArrayList<>();
      if (!existingLines.contains(line)) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
          writer.write(line);
          writer.newLine();
        }
      }
    } catch (IOException e) {
      LOGGER.log(Level.SEVERE, "Error writing to CSV file", e);
    }
  }

  private void runScript(Path script, String dbName, String csvRelativePath, Path helperScript, Path migrationDir)
      throws IOException, InterruptedException {

    Path csvPath = Path.of(MIGRATION_DIR, csvRelativePath);

    String command = "%s %s %s %s %s %s %s %s %s".formatted(
        script.toAbsolutePath(),
        databaseHost,
        databasePort,
        dbName,
        username,
        password,
        csvPath.toAbsolutePath(),
        migrationDir,
        helperScript.toAbsolutePath()
    );

    LOGGER.info(command);
    executeCommand(command);
  }

  private void runMigrationScript(Path script, String dbName, Path migrationDir)
      throws IOException, InterruptedException {
    String command = "%s %s %s %s %s %s %s %s".formatted(
        script.toAbsolutePath(),
        databaseHost,
        databasePort,
        dbName,
        username,
        password,
        "db_migration",
        migrationDir
    );

    LOGGER.info(command);
    executeCommand(command);
  }

  private boolean isValidDatabaseConfig() {
    return databaseName != null && databaseHost != null && databasePort != null && username != null && password != null;
  }

  private boolean isValidAuditDatabaseConfig() {
    return auditDatabaseName != null && databaseHost != null && databasePort != null && username != null && password != null;
  }

  private void executeCommand(String command) throws IOException, InterruptedException {
    Process process = Runtime.getRuntime().exec(command);

    new Thread(() -> readStream(process.getInputStream(), false)).start();
    new Thread(() -> readStream(process.getErrorStream(), true)).start();

    int exitCode = process.waitFor();
    LOGGER.info("Shell script executed with exit code: " + exitCode);
  }

  private void readStream(InputStream stream, boolean isError) {
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
      String line;
      while ((line = reader.readLine()) != null) {
        if (isError) {
          LOGGER.severe(line);
        } else {
          LOGGER.info(line);
        }
      }
    } catch (IOException e) {
      LOGGER.severe("Error reading process stream: " + e.getMessage());
    }
  }
}
