package com.africinvest.erp.repository.document;

import com.africinvest.erp.domain.document.DocumentSource;
import java.util.List;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface DocumentSourceRepository extends CrudRepository<DocumentSource, Long>,
    JpaSpecificationExecutor<DocumentSource> {

  @Query("select d from DocumentSource d where d.moduleName = ?1")
  List<DocumentSource> findByModuleName(String moduleName);

  @Query("select d from DocumentSource d where d.moduleName = ?1 and d.sectionName = ?2")
  DocumentSource findDocumentSourceByModuleNameAndSectionName(String moduleName, String sectionName);

  @Query("select d from DocumentSource d")
  List<DocumentSource> findAll();

  @Query("select ds  from DocumentSource ds")
  List<DocumentSource> findAllDocumentSources();

  @Query("select d from DocumentSource d where d.id = ?1")
  DocumentSource findBy_Id(Long id);

  @Query("select d.id from DocumentSource d where d.moduleName = ?1 and d.sectionName = ?2")
  Long findDocumentSourceIdByModuleNameAndSectionName(String moduleName, String sectionName);

  @Query("select d.id from DocumentSource d where d.moduleName in ?1")
  List<Long> findAllIdsByModuleNameIn(List<String> moduleNames);
}
