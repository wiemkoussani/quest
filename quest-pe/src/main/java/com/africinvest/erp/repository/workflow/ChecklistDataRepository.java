package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.ChecklistData;
import com.africinvest.erp.domain.workflow.ChecklistInstance;
import com.africinvest.erp.domain.workflow.WorkflowInstance;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface ChecklistDataRepository extends GenericDeleteRepository<ChecklistData, Long>,
    RevisionRepository<ChecklistData, Long, Integer> {

  @Query("select c from ChecklistData c order by c.workflowInstance.id DESC, c.checklistInstance.id DESC")
  List<ChecklistData> findByOrderByWorkflowInstance_IdDescChecklistInstance_IdDesc();

  @Query("select c from ChecklistData c where c.workflowInstance.id = ?1 and c.id not in ?2")
  List<ChecklistData> findByWorkflowInstanceIdAndIdNotIn(Long workflowInstanceId, List<Long> ids);


  public List<ChecklistData> findAllByChecklistInstance_IdAndWorkflowInstance_IdOrderById(
      Long schema_id,
      Long workflow_id);

  public List<ChecklistData> findAllByWorkflowInstance_Id(Long workflowInstance_id);

  @Modifying
  void deleteByWorkflowInstanceId(Long workflowInstanceId);

  Optional<List<ChecklistData>> findByChecklistInstanceAndWorkflowInstanceOrderBySubmissionTimeDesc(
      ChecklistInstance checklistInstance, WorkflowInstance workflowInstance);

  List<ChecklistData> findChecklistDataByWorkflowInstanceOrderBySubmissionTimeDesc(
      WorkflowInstance workflowInstance);

  Optional<ChecklistData> findByWorkflowInstanceIdAndChecklistInstanceId(
      Long workflowInstanceId, Long checklistInstanceId);

  @Query("SELECT c FROM ChecklistData c " +
         "JOIN c.workflowInstance wi " +
         "JOIN wi.dynamicLifeCycle dlc " +
         "WHERE dlc.deal.id IN :dealIds AND c.submission IS NOT NULL AND c.submission != '{}' ")
  List<ChecklistData> findChecklistsByDealIds(@Param("dealIds") List<Long> dealIds);

  @Query("select c from ChecklistData c")
  List<ChecklistData> findAll();
}

