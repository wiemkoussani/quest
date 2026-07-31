package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface WorkflowDefinitionRepository extends CrudRepository<WorkflowDefinition, Long>,
    RevisionRepository<WorkflowDefinition, Long, Integer> {

  Page<WorkflowDefinition> findAllByCustomWorkflowIdOrderByWorkflowModificationDateDesc(
      Long customWorkflowId,
      Pageable pageable);

  WorkflowDefinition findFirst1ByOrderByWorkflowModificationDateDesc();

  WorkflowDefinition findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(
      Long customWorkflowId);

  @Query("select count(wd) "
      + "from WorkflowDefinition as wd "
      + "where (wd.id = ?1) "
      + "and (wd in (select distinct(dlc.workflowDefinition) from DynamicLifeCycle as dlc)) "
  )
  long isWorkflowDefinitionUsed(Long workflowDefinitionId);

  List<WorkflowDefinition> findByCustomWorkflowIdAndObsoleteIsFalse(Long customWorkflowId);

  @EntityGraph(attributePaths = {"statusGroup", "statusGroup.status"})
  @Query("select workflowDefinition from WorkflowDefinition as workflowDefinition where workflowDefinition in (select distinct(dynamicLifeCycle.workflowDefinition) from DynamicLifeCycle as dynamicLifeCycle) order by workflowDefinition.workflowModificationDate")
  List<WorkflowDefinition> findAllUsedWorkflowDefinition();

  @Query("select workflowDefinition from WorkflowDefinition as workflowDefinition where workflowDefinition in (select distinct(dynamicLifeCycle.workflowDefinition) from DynamicLifeCycle as dynamicLifeCycle) order by workflowDefinition.workflowModificationDate desc")
  List<WorkflowDefinition> findLastUsedWorkflowDefinition(Pageable limit);

  @Query("select workflowDefinition from WorkflowDefinition as workflowDefinition where workflowDefinition.customWorkflow.id = ?1 and workflowDefinition in (select distinct(dynamicLifeCycle.workflowDefinition) from DynamicLifeCycle as dynamicLifeCycle) order by workflowDefinition.workflowModificationDate desc")
  List<WorkflowDefinition> findLastUsedWorkflowDefinitionByCustomWorkflow(Long customWorkflowId,
      Pageable limit);

  WorkflowDefinition findByTransitionSnapshotId(Long id);

}
