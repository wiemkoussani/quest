package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.CustomWorkflow;
import com.africinvest.erp.domain.workflow.ProcessDefinition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcessDefinitionRepository extends CrudRepository<ProcessDefinition, Long>,
    RevisionRepository<ProcessDefinition, Long, Integer> {

  public Page<ProcessDefinition> findAll(Specification sp, Pageable pageable);

  @Query("select processDefinition from ProcessDefinition as processDefinition where processDefinition.active = true")
  public List<ProcessDefinition> getProcessDefinitionList();

  @Query("select processDefinition from ProcessDefinition as processDefinition where processDefinition.active = true and processDefinition.workflow = ?1")
  public List<ProcessDefinition> getActiveProcessDefinitionListByWorkflow(CustomWorkflow workflow);

  @Query("select processDefinition "
      + "from ProcessDefinition as processDefinition "
      + "where processDefinition.active = true "
      + "and processDefinition.workflow.id = ?1")
  public List<ProcessDefinition> getActiveProcessDefinitionListByWorkflow_Id(Long workflowId);
}
