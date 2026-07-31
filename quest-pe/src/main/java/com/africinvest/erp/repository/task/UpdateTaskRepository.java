package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.UpdateTask;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface UpdateTaskRepository extends CrudRepository<UpdateTask, Long> {

  @Query(value = "select task from UpdateTask as task where task.createdBy.id =?1 and task.active = true ")
  List<UpdateTask> findActiveByUser(Long userId);

  @Modifying
  @Query(value = "update UpdateTask task set task.active = false where task.id = ?1 ")
  void setUpdateTaskActive(Long taskId);

  @Query(value = "select tasks from UpdateTask as tasks where tasks.relatedDocument.id = ?1 and tasks.active = true")
  List<UpdateTask> findActiveByDocument(Long DocumentId);
}
