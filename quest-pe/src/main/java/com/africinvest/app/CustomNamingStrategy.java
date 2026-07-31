package com.africinvest.app;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import jakarta.persistence.*;
import org.hibernate.boot.model.naming.*;

public class CustomNamingStrategy extends ImplicitNamingStrategyLegacyJpaImpl {

  private static final Logger logger = Logger.getLogger(CustomNamingStrategy.class.getName());

  // Directories
  private static final String BASE_DIR = "src/main/java/com/africinvest/migration/manual";
  private static final String MIGRATION_DIR = System.getProperty("migration.external.dir", BASE_DIR);
  private static final String TABLES_LIST_DIR = MIGRATION_DIR + "/bloc2/tablesList";
  private static final String MIGRATION_TABLES_DIR = MIGRATION_DIR + "/bloc2/migration";
  private static final String MIGRATION_COLUMNS_DIR = MIGRATION_DIR + "/bloc3/migration";
  private static final String COLUMNS_LIST_DIR = MIGRATION_DIR + "/bloc3/columnsList";
  private static final String TRACKING_DIR = MIGRATION_DIR + "/bloc1/migration";

  // Files
  private static final String PRINCIPAL_TABLES_FILE_PATH = TABLES_LIST_DIR + "/tables_names.csv";
  private static final String AUDIT_TABLES_FILE_PATH = TABLES_LIST_DIR + "/audit_tables_names.csv";
  private static final String ELEMENT_COLLECTION_COLUMNS_FILE_PATH = COLUMNS_LIST_DIR + "/columns_names.csv";
  private static final String ELEMENT_COLLECTION_COLUMNS_AUDIT_FILE_PATH = COLUMNS_LIST_DIR + "/audit_columns_names.csv";

  // Flags
  private final boolean generateTableNamingFiles =
      Boolean.parseBoolean(System.getProperty("database.generateTableNamingFiles.enabled", "false"));

  static {
    try {
      deleteFilesInDirectory(TABLES_LIST_DIR);
      deleteFilesInDirectory(MIGRATION_TABLES_DIR);
      deleteFilesInDirectory(MIGRATION_COLUMNS_DIR);
      deleteFilesInDirectory(COLUMNS_LIST_DIR);
      deleteFilesInDirectory(TRACKING_DIR);
    } catch (IOException e) {
      logger.log(Level.INFO, "Error deleting files: " + e);
    }
  }

  private static void deleteFilesInDirectory(String directoryPath) throws IOException {
    Path dirPath = Path.of(directoryPath);
    if (Files.exists(dirPath) && Files.isDirectory(dirPath)) {
      try (Stream<Path> paths = Files.list(dirPath)) {
        paths
            .filter(Files::isRegularFile)
            .filter(path -> {
              String fileName = path.getFileName().toString().toLowerCase();
              return !fileName.equals("readme") && !fileName.equals("readme.md");
            })
            .forEach(path -> {
              try {
                Files.deleteIfExists(path);
              } catch (IOException e) {
                logger.log(Level.WARNING, "Could not delete file: " + path, e);
              }
            });
      }
    }
  }



  // ---------- Hibernate Naming Overrides ----------

  @Override
  public Identifier determineCollectionTableName(ImplicitCollectionTableNameSource source) {
    Identifier tableName = super.determineCollectionTableName(source);
    String className = source.getOwningEntityNaming().getClassName();
    String resolvedName = resolveExplicitTableName(className);

    String owningTableName = source.getOwningPhysicalTableName().getText();
    String associationName = source.getOwningAttributePath().getProperty();

    String tableNameText = (resolvedName != null ? resolvedName
        : convertTableNameToSnakeCaseSingular(owningTableName, "")) + "__" +
        convertTableNameToSnakeCaseSingular(associationName, "");

    if (generateTableNamingFiles) {
      List<String> primaryKeys = getPrimaryKeyColumns(source.getOwningEntityNaming().getEntityName());
      writeCollectionOrJoinTableInfo(
          (resolvedName != null ? resolvedName : owningTableName),
          tableName.getText(),
          tableNameText,
          primaryKeys,
          resolvedName == null
      );
    }

    return generateTableNamingFiles ? tableName : Identifier.toIdentifier(tableNameText);
  }


  @Override
  public Identifier determineJoinTableName(ImplicitJoinTableNameSource source) {
    Identifier tableName = super.determineJoinTableName(source);
    String className = source.getOwningEntityNaming().getClassName();
    String resolvedName = resolveExplicitTableName(className);

    String physicalTableName = source.getOwningPhysicalTableName();
    String associationName = source.getAssociationOwningAttributePath().getProperty();

    String tableNameText = (resolvedName != null ? resolvedName
        : convertTableNameToSnakeCaseSingular(physicalTableName, "")) + "__" +
        convertTableNameToSnakeCaseSingular(associationName, "");

    if (generateTableNamingFiles) {
      List<String> primaryKeys = getPrimaryKeyColumns(source.getOwningEntityNaming().getEntityName());
      writeCollectionOrJoinTableInfo(
          (resolvedName != null ? resolvedName : physicalTableName),
          tableName.getText(),
          tableNameText,
          primaryKeys,
          resolvedName == null
      );
    }

    return generateTableNamingFiles ? tableName : Identifier.toIdentifier(tableNameText);
  }

  @Override
  public Identifier determinePrimaryTableName(ImplicitEntityNameSource source) {
    Identifier tableName = super.determinePrimaryTableName(source);
    String className = source.getEntityNaming().getClassName();
    String resolvedName = resolveExplicitTableName(className);

    String tableNameText = resolvedName != null
        ? resolvedName
        : convertTableNameToSnakeCaseSingular(tableName.getText(), "");

    if (generateTableNamingFiles && resolvedName == null) {
      writeToCSV(tableName.getText() + ", " + tableNameText, PRINCIPAL_TABLES_FILE_PATH);
      writeToCSV(tableName.getText() + "_AUD" + ", " + tableNameText + "_AUD", AUDIT_TABLES_FILE_PATH);
    }

    return generateTableNamingFiles ? tableName : Identifier.toIdentifier(tableNameText);
  }

  @Override
  public Identifier determineForeignKeyName(ImplicitForeignKeyNameSource source) {
    return generateHashedConstraintName(source, "FK_");
  }

  private Identifier generateHashedConstraintName(ImplicitConstraintNameSource source, String prefix) {
    return toIdentifier(
        NamingHelper.INSTANCE.generateHashedConstraintName(prefix, source.getTableName(), source.getColumnNames()),
        source.getBuildingContext()
    );
  }

  // ---------- Utilitaires ----------

  private String resolveExplicitTableName(String className) {
    try {
      Class<?> clazz = Class.forName(className);
      if (clazz.isAnnotationPresent(Table.class)) {
        Table table = clazz.getAnnotation(Table.class);
        if (!table.name().isEmpty()) return table.name();
      }
      if (clazz.isAnnotationPresent(Entity.class)) {
        Entity entity = clazz.getAnnotation(Entity.class);
        if (!entity.name().isEmpty()) return entity.name();
      }
    } catch (ClassNotFoundException ignored) {
    }
    return null;
  }

  private void writeCollectionOrJoinTableInfo(String className, String originalName, String convertedName, List<String> primaryKeys,
                                              boolean toMigrate) {
    if (toMigrate) {
      for (String key : primaryKeys) {
        String originalCol = className + "_" + key;
        String convertedCol = convertTableNameToSnakeCaseSingular(className, "") + "_" + key;

        writeToCSV(originalName + ", " + convertedName + ", " + originalCol + ", " + convertedCol,
            ELEMENT_COLLECTION_COLUMNS_FILE_PATH);
        writeToCSV(originalName + "_AUD" + ", " + convertedName + "_AUD" + ", " + originalCol + ", " + convertedCol,
            ELEMENT_COLLECTION_COLUMNS_AUDIT_FILE_PATH);
      }
    }

    writeToCSV(originalName + ", " + convertedName, PRINCIPAL_TABLES_FILE_PATH);
    writeToCSV(originalName + "_AUD" + ", " + convertedName + "_AUD", AUDIT_TABLES_FILE_PATH);
  }

  private List<String> getPrimaryKeyColumns(String entityClassName) {
    try {
      Class<?> entityClass = Class.forName(entityClassName);
      List<String> primaryKeys = new ArrayList<>();

      while (entityClass != null) {
        for (Field field : entityClass.getDeclaredFields()) {
          if (field.isAnnotationPresent(EmbeddedId.class)) {
            return Arrays.stream(field.getType().getDeclaredFields())
                .map(f -> f.isAnnotationPresent(Column.class) ? f.getAnnotation(Column.class).name() : f.getName())
                .collect(Collectors.toList());
          } else if (field.isAnnotationPresent(Id.class)) {
            primaryKeys.add(field.isAnnotationPresent(Column.class)
                ? field.getAnnotation(Column.class).name()
                : field.getName());
          }
        }
        entityClass = entityClass.getSuperclass();
      }

      if (!primaryKeys.isEmpty()) {
        return primaryKeys;
      }
    } catch (ClassNotFoundException e) {
      logger.log(Level.SEVERE, "Entity class not found: " + entityClassName, e);
    }

    return Collections.singletonList(entityClassName.toLowerCase() + "id");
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
      logger.log(Level.SEVERE, "Error writing to CSV file", e);
    }
  }

  public String convertTableNameToSnakeCaseSingular(String tableName, String prefix) {
    List<String> words = splitTableName(tableName);
    String result = String.join("_", words);
    return (prefix != null && !prefix.isEmpty()) ? prefix + "_" + result : result;
  }

  public List<String> splitTableName(String tableName) {
    List<String> words = new ArrayList<>();
    StringBuilder currentWord = new StringBuilder();
    char[] chars = tableName.toCharArray();

    for (int i = 0; i < chars.length; i++) {
      char currentChar = chars[i];
      if (currentChar == '_') {
        if (!currentWord.isEmpty()) {
          words.add(currentWord.toString().toLowerCase());
          currentWord.setLength(0);
        }
        continue;
      }

      boolean boundary = (i > 0 && Character.isLowerCase(chars[i - 1]) && Character.isUpperCase(currentChar)) ||
          (i > 0 && Character.isUpperCase(chars[i - 1]) && Character.isUpperCase(currentChar)
              && i + 1 < chars.length && Character.isLowerCase(chars[i + 1]));

      if (boundary && currentWord.length() > 0) {
        words.add(currentWord.toString().toLowerCase());
        currentWord.setLength(0);
      }

      currentWord.append(currentChar);
    }

    if (!currentWord.isEmpty()) {
      words.add(currentWord.toString().toLowerCase());
    }

    return words;
  }
}
