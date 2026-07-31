package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.TaskOpportunityValidation;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskOpportunityValidationRepository extends JpaRepository<TaskOpportunityValidation, Long> {
  List<TaskOpportunityValidation> findByConcernedUserIdAndStatus(Long userId, TaskStatusEnum status);
}
