package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.TaskOpportunityDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskOpportunityDefinitionRepository extends JpaRepository<TaskOpportunityDefinition, Long> {
  TaskOpportunityDefinition findByDealOpportunityId(Long id);

}
