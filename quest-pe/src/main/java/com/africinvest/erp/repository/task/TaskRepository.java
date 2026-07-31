package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.task.Task;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends CrudRepository<Task, Long>,
    RevisionRepository<Task, Long, Integer> {

  @Modifying
  @NativeQuery("UPDATE task SET createdBy_id = NULL WHERE createdBy_id = :userId")
  void updateByCreatedBy(@Param("userId") Long userId);
}
