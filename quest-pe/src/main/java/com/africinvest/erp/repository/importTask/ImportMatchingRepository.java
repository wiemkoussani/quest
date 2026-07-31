package com.africinvest.erp.repository.importTask;

import com.africinvest.erp.domain.ImportTaskAndMatching.ImportMatching;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImportMatchingRepository extends JpaRepository<ImportMatching, Long>,
    JpaSpecificationExecutor<ImportMatching>,
    RevisionRepository<ImportMatching, Long, Integer> {

  boolean existsByNameAndUser(String name, AIUser user);

  ImportMatching findByNameAndUser(String name, AIUser user);

  ImportMatching findByName(String name);

  List<ImportMatching> findAllByUser(AIUser user);

  List<ImportMatching> findAllByUserAndType(AIUser user, ImportTypeEnum type);
}
