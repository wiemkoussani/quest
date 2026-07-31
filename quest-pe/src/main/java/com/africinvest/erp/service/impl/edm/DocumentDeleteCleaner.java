package com.africinvest.erp.service.impl.edm;

import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DocumentDeleteCleaner {


  private final EntityManager entityManager;

  public void cleanupForeignKeyReferences(Long documentId) {
    String sql = """
        SELECT TABLE_NAME, COLUMN_NAME 
        FROM information_schema.KEY_COLUMN_USAGE 
        WHERE REFERENCED_TABLE_NAME = 'document' 
        AND REFERENCED_COLUMN_NAME = 'id'
        AND TABLE_SCHEMA = DATABASE()
        """;

    Query query = entityManager.createNativeQuery(sql);
    List<Object[]> foreignKeys = query.getResultList();

    for (Object[] fk : foreignKeys) {
      String tableName = (String) fk[0];
      String columnName = (String) fk[1];

      entityManager.createNativeQuery(
          "DELETE FROM " + tableName + " WHERE " + columnName + " = ?"
      ).setParameter(1, documentId).executeUpdate();
    }
  }
}
