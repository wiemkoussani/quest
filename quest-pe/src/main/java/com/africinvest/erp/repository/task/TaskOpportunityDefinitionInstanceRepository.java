package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.TaskOpportunityDefinitionInstance;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskOpportunityDefinitionInstanceRepository extends JpaRepository<TaskOpportunityDefinitionInstance, Long> {
  List<TaskOpportunityDefinitionInstance> findAllByStatus(TaskStatusEnum status);

  @Query("select taskOpportunityDefinitionInstance from TaskOpportunityDefinitionInstance as taskOpportunityDefinitionInstance order by taskOpportunityDefinitionInstance.id desc")
  Page<TaskOpportunityDefinitionInstance> findAllOrderByIdDesc(Pageable pageable);
}
