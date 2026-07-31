package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.ChecklistInstance;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ChecklistInstanceRepository extends CrudRepository<ChecklistInstance, Long>,
    RevisionRepository<ChecklistInstance, Long, Integer> {

  @Query("select c from ChecklistInstance c order by c.customChecklist.id DESC, c.id DESC")
  List<ChecklistInstance> findByOrderByCustomChecklist_IdDescIdDesc();

  public List<ChecklistInstance> findByCustomChecklist_IdOrderByCreationTimeDesc(
      Long customChecklist_id);

  public Optional<ChecklistInstance> findByChecklistMetaData_Id(Long id);
}
