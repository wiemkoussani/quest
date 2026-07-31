package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.CustomChecklist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CustomChecklistRepository extends CrudRepository<CustomChecklist, Long>,
    RevisionRepository<CustomChecklist, Long, Integer> {

  public Page<CustomChecklist> findAllByActiveTrueAndNameContainingIgnoreCase(String name, Pageable pageable);

  @Modifying
  @Query("delete from CustomChecklist as customChecklist where customChecklist.id not in (select checklistInstance.customChecklist.id from ChecklistInstance as checklistInstance)")
  public void deleteCustomChecklistHavingEmptyChecklistInstanceList();
}
