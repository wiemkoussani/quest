package com.africinvest.app;


import lombok.RequiredArgsConstructor;
import org.reflections.Reflections;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.*;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.Metamodel;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CheckOrphanIds {

  private final EntityManager entityManager;
  private final javax.sql.DataSource dataSource;
  @Value("${application.databaseAnalyticsDirectory}")
  protected String fileLocation;

  public static List<Class<?>> getParentClass(Map<Class<?>, List<Class<?>>> singleTable, Class<?> childClass) {
    for (Map.Entry<Class<?>, List<Class<?>>> entry : singleTable.entrySet()) {
      if (entry.getValue().contains(childClass)) {
        return List.of(entry.getKey());
      }
    }
    return null;
  }

  public Map<Class<?>, List<Class<?>>> getEntityHierarchy(String packageName) {

    Reflections reflections = new Reflections(packageName);

    Set<Class<?>> allEntities = reflections.getTypesAnnotatedWith(Entity.class);

    Set<Class<?>> perentEntities = reflections.getTypesAnnotatedWith(Entity.class).stream()
        .filter(entity -> entity.isAnnotationPresent(Inheritance.class) &&
            entity.getAnnotation(Inheritance.class).strategy() == InheritanceType.TABLE_PER_CLASS)
        .collect(Collectors.toSet());
    Map<Class<?>, List<Class<?>>> entityHierarchy = new HashMap<>();

    for (Class<?> entity : perentEntities) {
      List<Class<?>> childEntities = allEntities.stream()
          .filter(child -> entity.isAssignableFrom(child) && !child.equals(entity))
          .collect(Collectors.toList());

      if (!childEntities.isEmpty()) {
        entityHierarchy.put(entity, childEntities);
      }
    }

    return entityHierarchy;
  }

  public Map<Class<?>, List<Class<?>>> getDefaultAndSingleTableEntityHierarchy(String packageName) {
    Reflections reflections = new Reflections(packageName);

    Set<Class<?>> allEntities = reflections.getTypesAnnotatedWith(Entity.class);

    Set<Class<?>> singleTableEntities = allEntities.stream()
        .filter(entity -> entity.isAnnotationPresent(Inheritance.class) &&
            entity.getAnnotation(Inheritance.class).strategy() == InheritanceType.SINGLE_TABLE)
        .collect(Collectors.toSet());

    Set<Class<?>> defaultSingleTableEntities = allEntities.stream()
        .filter(entity ->
            !entity.isAnnotationPresent(Inheritance.class) &&
                allEntities.stream().anyMatch(child -> entity.isAssignableFrom(child) && !child.equals(entity)) &&
                allEntities.stream().noneMatch(parent -> parent.isAssignableFrom(entity) && !parent.equals(entity)))
        .collect(Collectors.toSet());

    Set<Class<?>> parentEntities = new HashSet<>();
    parentEntities.addAll(singleTableEntities);
    parentEntities.addAll(defaultSingleTableEntities);

    Map<Class<?>, List<Class<?>>> entityHierarchy = new HashMap<>();

    for (Class<?> entity : parentEntities) {
      List<Class<?>> childEntities = allEntities.stream()
          .filter(child -> entity.isAssignableFrom(child) && !child.equals(entity))
          .collect(Collectors.toList());

      if (!childEntities.isEmpty()) {
        entityHierarchy.put(entity, childEntities);
      }
    }

    return entityHierarchy;
  }

  @PostConstruct
  public void checkForeignKeys() {
    String packageName = "com.africinvest.erp.domain";
    Map<Class<?>, List<Class<?>>> singleTable = getDefaultAndSingleTableEntityHierarchy(packageName);
    Map<Class<?>, List<Class<?>>> tablePerClass = getEntityHierarchy(packageName);

    try (Connection connection = dataSource.getConnection()) {
      Metamodel metamodel = entityManager.getMetamodel();
      Set<EntityType<?>> entities = metamodel.getEntities();

      for (EntityType<?> entity : entities) {
        // Récupérer le nom de la table
        String tableName = getTableName(entity, getParentClass(singleTable, entity.getJavaType()));
        Set<Attribute<?, ?>> attributes = (Set<Attribute<?, ?>>) entity.getAttributes();

        for (Attribute<?, ?> attribute : attributes) {
          if (!isFieldDeclaredDirectly(entity, attribute) || isMappedByRelation(attribute)) {
            // Ignore les champs hérités
            continue;
          }
          if (attribute.isAssociation()) {
            switch (attribute.getPersistentAttributeType()) {
              case MANY_TO_ONE, ONE_TO_ONE -> {
                String columnName = getJoinColumnName(entity, attribute);
                // boolean hasForeignKey = checkForeignKey(connection, tableName, columnName);

                // Étape 1 : Obtenir la classe de l'entité
                Class<?> entityClass = attribute.getDeclaringType().getJavaType();

                EntityType<?> entityType = metamodel.entity(entityClass);

                hasOrphanIds(connection, tableName, columnName,
                    getTableName2(attribute.getJavaType(), getParentClass(singleTable, attribute.getJavaType())),
                    getChildTableNames(attribute.getJavaType(), tablePerClass, getParentClass(singleTable, attribute.getJavaType())));
              }
              default -> {
              }
            }
          }
        }
      }
    } catch (Exception e) {
      System.err.println("Error during foreign key verification. " + e.getMessage());
      System.exit(1);
    }
  }


  private boolean isMappedByRelation(Attribute<?, ?> attribute) {
    Member member = attribute.getJavaMember();
    if (member instanceof Field field) {
      OneToOne oneToOne = field.getAnnotation(OneToOne.class);

      return (oneToOne != null && !oneToOne.mappedBy().isEmpty());
    }
    return false;
  }


  private boolean isFieldDeclaredDirectly(EntityType<?> entity, Attribute<?, ?> attribute) {
    Class<?> javaType = entity.getJavaType();
    String fieldName = attribute.getName();

    for (Field declaredField : javaType.getDeclaredFields()) {
      if (declaredField.getName().equals(fieldName)) {
        return true;
      }
    }
    return false;
  }

  private String getJoinColumnName(EntityType<?> entity, Attribute<?, ?> attribute) {
    Member member = attribute.getJavaMember();
    if (member instanceof Field field) {
      JoinColumn joinColumn = field.getAnnotation(JoinColumn.class);
      if (joinColumn != null && !joinColumn.name().isEmpty()) {
        return joinColumn.name();
      }
    }
    return attribute.getName() + "_id";
  }


  private String getTableName(EntityType<?> entity, List<Class<?>> singleTable) {
    Class<?> javaType = singleTable != null && !singleTable.isEmpty() ? singleTable.get(0) : entity.getJavaType();
    jakarta.persistence.Table tableAnnotation = javaType.getAnnotation(jakarta.persistence.Table.class);

    if (tableAnnotation != null && !tableAnnotation.name().isEmpty()) {
      return tableAnnotation.name();
    }

    jakarta.persistence.Entity entityAnnotation = javaType.getAnnotation(jakarta.persistence.Entity.class);

    if (entityAnnotation != null && !entityAnnotation.name().isEmpty()) {
      return entityAnnotation.name();
    }
    return javaType.getSimpleName();
  }

  private String getTableName2(Class<?> entity, List<Class<?>> singleTable) {
    Class<?> javaType = singleTable == null || singleTable.isEmpty() ? entity : singleTable.get(0);
    jakarta.persistence.Table tableAnnotation = javaType.getAnnotation(jakarta.persistence.Table.class);

    if (tableAnnotation != null && !tableAnnotation.name().isEmpty()) {
      return tableAnnotation.name();
    }

    jakarta.persistence.Entity entityAnnotation = javaType.getAnnotation(jakarta.persistence.Entity.class);

    if (entityAnnotation != null && !entityAnnotation.name().isEmpty()) {
      return entityAnnotation.name();
    }
    return javaType.getSimpleName();
  }


  private boolean tableExists(Connection connection, String tableName) throws SQLException {
    String checkQuery = "SELECT 1 FROM information_schema.tables WHERE table_schema = ? AND table_name = ?";
    try (PreparedStatement ps = connection.prepareStatement(checkQuery)) {
      ps.setString(1, connection.getCatalog()); // Schéma actuel
      ps.setString(2, tableName);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  private boolean columnExists(Connection connection, String tableName, String columnName) throws SQLException {
    String checkQuery = "SELECT 1 FROM information_schema.COLUMNS WHERE table_schema = ? AND table_name = ? AND column_name = ?";
    try (PreparedStatement ps = connection.prepareStatement(checkQuery)) {
      ps.setString(1, connection.getCatalog()); // Schéma actuel
      ps.setString(2, tableName);
      ps.setString(3, columnName);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  private void hasOrphanIds(Connection connection, String tableName, String columnName,
      String referencedTableName, List<String> childTables) throws SQLException {
    List<String> validTables = new ArrayList<>();

    try {
      if (!tableExists(connection, tableName) || !columnExists(connection, tableName, columnName)) {
        System.out.println("ERROR table or Colum not exist: " + tableName + "  : " + columnName);
        return;
      }
      if (tableExists(connection, referencedTableName)) {
        validTables.add(referencedTableName);
      } else {
        System.out.println("ERROR referencedTableName not exist: " + tableName);
      }
      for (String childTable : childTables) {
        if (tableExists(connection, childTable)) {
          validTables.add(childTable);
        } else {
          System.out.println("ERROR childTable not exist: " + tableName);
        }
      }
    } catch (Exception e) {
      return;
    }

    if (validTables.isEmpty()) {
      return;
    }

    StringBuilder unionQuery = new StringBuilder();
    for (String validTable : validTables) {
      if (!unionQuery.isEmpty()) {
        unionQuery.append(" UNION ");
      }
      unionQuery.append("SELECT id FROM ").append(validTable).append(" WHERE true");
    }

    String query = String.format(
        "SELECT %s FROM %s WHERE %s IS NOT NULL AND  %s NOT IN (%s)",
        columnName, tableName, columnName, columnName, unionQuery
    );

    try (PreparedStatement ps = connection.prepareStatement(query);
        ResultSet rs = ps.executeQuery()) {
      if (rs.next()) {
        writeToFile(query + ";");
      }
    }
  }

  private void writeToFile(String content) {
    String formattedDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    String fullPath = this.fileLocation + formattedDate + ".sql";
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(fullPath, true))) {
      writer.write(content);
      writer.newLine();
    } catch (IOException e) {
      System.err.println("Failed to write to file: " + e.getMessage());
    }
  }

  private List<String> getChildTableNames(Class<?> entityType, Map<Class<?>, List<Class<?>>> tablePerClass, List<Class<?>> singleTable) {
    List<Class<?>> a = tablePerClass.get(entityType);
    if (a == null) {
      return new ArrayList<>();
    } else {
      return a.stream().map(element -> getTableName1(element, singleTable)).toList();
    }
  }

  private String getTableName1(Class<?> element, List<Class<?>> singleTable) {
    Class<?> inter = singleTable != null && !singleTable.isEmpty() ? singleTable.get(0) : element;
    jakarta.persistence.Table tableAnnotation = inter.getAnnotation(jakarta.persistence.Table.class);

    if (tableAnnotation != null && !tableAnnotation.name().isEmpty()) {
      return tableAnnotation.name();
    }

    jakarta.persistence.Entity entityAnnotation = inter.getAnnotation(jakarta.persistence.Entity.class);

    if (entityAnnotation != null && !entityAnnotation.name().isEmpty()) {
      return entityAnnotation.name();
    }
    return inter.getSimpleName();
  }
}

