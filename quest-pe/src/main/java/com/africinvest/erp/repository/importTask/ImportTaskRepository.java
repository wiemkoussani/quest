package com.africinvest.erp.repository.importTask;

import com.africinvest.erp.domain.ImportTaskAndMatching.ImportTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImportTaskRepository extends JpaRepository<ImportTask, Long>,
    JpaSpecificationExecutor<ImportTask>,
    RevisionRepository<ImportTask, Long, Integer> {

  List<ImportTask> findAllByUserOrderByCreationDateDesc(AIUser user);
}
