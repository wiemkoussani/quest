package com.africinvest.app;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.Metamodel;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Component
@RequiredArgsConstructor
public class ForeignKeyChecker {

  private final EntityManager entityManager;
  private final javax.sql.DataSource dataSource;

  @PostConstruct
  public void checkForeignKeys() {
    List<String> errors = new ArrayList<>();

    try (Connection connection = dataSource.getConnection()) {
      Metamodel metamodel = entityManager.getMetamodel();
      Set<EntityType<?>> entities = metamodel.getEntities();

      for (EntityType<?> entity : entities) {
        // Récupérer le nom de la table
        String tableName = getTableName(entity);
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
                boolean hasForeignKey = checkForeignKey(connection, tableName, columnName);

                // Étape 1 : Obtenir la classe de l'entité
                Class<?> entityClass = attribute.getDeclaringType().getJavaType();

                EntityType<?> entityType = metamodel.entity(entityClass);
                if (!hasForeignKey && !attribute.getJavaType().getSimpleName().equals("Parameter")
                    && !attribute.getJavaType().getSimpleName().equals("ComplianceEntityCustomField")
                    && !attribute.getJavaType().getSimpleName().equals("FollowOnDeal")
                    && !tableName.equals("ComplianceEntityCustomField")
                    && !tableName.equals("FollowOnDeal")
                    && hasOrphanIds(connection, tableName, columnName, getTableName(entityType),
                    getChildTableNames(getTableName(entityType)))) {
                  errors.add(String.format(" %s | %s | %s | %s", tableName, attribute.getName(), attribute.getJavaType().getSimpleName(),
                      columnName));
                }
              }
//              case MANY_TO_MANY -> {
//                String joinTableName = getJoinTableName(entity, attribute);
//                List<String> fkColumns = getManyToManyColumns(attribute);
//                Class<?> relatedEntityType = ((PluralAttribute<?, ?, ?>) attribute).getElementType().getJavaType();
//
//                for (String fkColumn : fkColumns) {
//                  boolean hasJoinTableFk = checkForeignKey(connection, joinTableName, fkColumn);
//                  if (!hasJoinTableFk && !relatedEntityType.getSimpleName().equals("Parameter")) {
//                    errors.add(String.format(" %s | %s | %s | %s | %s", entity.getName(), attribute.getName(), joinTableName, relatedEntityType.getSimpleName(), fkColumn));
//                  }
//                }
//              }

              //              case MANY_TO_ONE, ONE_TO_ONE -> {
//                String columnName = getJoinColumnName(entity, attribute);
//                boolean hasForeignKey = checkForeignKey(connection, tableName, columnName);
//                if (!hasForeignKey && !attribute.getJavaType().getSimpleName().equals("Parameter")) {
//                  errors.add(String.format(" %s | %s | %s | %s", tableName, attribute.getName(), attribute.getJavaType().getSimpleName(), columnName));
//                }
//              }
              default -> {
              }
            }
          }
        }
      }

      if (!errors.isEmpty()) {
        System.err.println("Foreign key issues detected : " + errors.size());
        errors.forEach(System.err::println);
        throw new IllegalStateException("Missing foreign keys detected. Application stopping.");
      }

      System.out.println("All foreign keys are present.");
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

    // Récupère tous les champs directement déclarés dans la classe
    for (Field declaredField : javaType.getDeclaredFields()) {
      if (declaredField.getName().equals(fieldName)) {
        return true; // Champ directement déclaré
      }
    }
    return false; // Champ hérité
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

  private String getJoinTableName(EntityType<?> entity, Attribute<?, ?> attribute) {
    Member member = attribute.getJavaMember();
    if (member instanceof Field field) {
      jakarta.persistence.JoinTable joinTable = field.getAnnotation(jakarta.persistence.JoinTable.class);
      if (joinTable != null && !joinTable.name().isEmpty()) {
        return joinTable.name();
      }
    }
    return entity.getName() + "_" + attribute.getName();
  }

  private List<String> getManyToManyColumns(Attribute<?, ?> attribute) {
    Member member = attribute.getJavaMember();
    List<String> columns = new ArrayList<>();
    if (member instanceof Field field) {
      jakarta.persistence.JoinTable joinTable = field.getAnnotation(jakarta.persistence.JoinTable.class);
      if (joinTable != null) {
        for (JoinColumn joinColumn : joinTable.joinColumns()) {
          columns.add(joinColumn.name());
        }
        for (JoinColumn inverseJoinColumn : joinTable.inverseJoinColumns()) {
          columns.add(inverseJoinColumn.name());
        }
      }
    }
    return columns;
  }

  private String getTableName(EntityType<?> entity) {
    Class<?> javaType = entity.getJavaType();
    jakarta.persistence.Table tableAnnotation = javaType.getAnnotation(jakarta.persistence.Table.class);

    if (tableAnnotation != null && !tableAnnotation.name().isEmpty()) {
      return tableAnnotation.name();
    }

    // Si l'annotation @Table n'est pas présente, utilisez le nom par défaut de l'entité
    return entity.getName();
  }

  private boolean checkForeignKey(Connection connection, String tableName, String columnName) throws SQLException {
    String query = "SELECT CONSTRAINT_NAME FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE " +
        "WHERE REFERENCED_TABLE_NAME IS NOT NULL AND TABLE_NAME = ? AND COLUMN_NAME = ?  AND TABLE_SCHEMA = 'finale'";
    try (PreparedStatement ps = connection.prepareStatement(query)) {
      ps.setString(1, tableName);
      ps.setString(2, columnName);

      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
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

  private boolean hasOrphanIds(Connection connection, String tableName, String columnName,
      String referencedTableName, List<String> childTables) throws SQLException {
    // Vérifier si les tables existent
    List<String> validTables = new ArrayList<>();

    try {
      if (tableExists(connection, referencedTableName)) {
        validTables.add(referencedTableName);
      }
      for (String childTable : childTables) {
        if (tableExists(connection, childTable)) {
          validTables.add(childTable);
        }
      }
    } catch (Exception e) {
      return false;
    }

    // Si aucune table valide, retourner false (pas de vérification possible)
    if (validTables.isEmpty()) {
      return false;
    }

    // Construire la clause UNION avec les tables valides
    StringBuilder unionQuery = new StringBuilder();
    for (String validTable : validTables) {
      if (unionQuery.length() > 0) {
        unionQuery.append(" UNION ");
      }
      unionQuery.append("SELECT id FROM ").append(validTable).append(" WHERE true");
    }

    // Construire la requête principale
    String query = String.format(
        "SELECT %s FROM %s WHERE %s NOT IN (%s)",
        columnName, tableName, columnName, unionQuery
    );

    try (PreparedStatement ps = connection.prepareStatement(query);
        ResultSet rs = ps.executeQuery()) {
      if (rs.next()) {
        System.out.println(query);
      }
      return rs.next();
    }
  }


  private List<String> getChildTableNames(String parentTableName) {
    Map<String, List<String>> map = Map.of("AfricinvestEntity",
        Arrays.asList("AIUser", "Company", "Contact", "Fund", "FundRaising", "Investor", "InvestorVehicle", "SPV", "Tag"));
    return map.get(parentTableName);
  }

}

