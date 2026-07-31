package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.TaskOpportunityEvaluation;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskOpportunityEvaluationRepository extends JpaRepository<TaskOpportunityEvaluation, Long> {
  List<TaskOpportunityEvaluation> findByConcernedUserIdAndStatus(Long userId, TaskStatusEnum status);
}
