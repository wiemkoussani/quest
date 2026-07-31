package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.CustomWorkflow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface CustomWorkflowRepository extends CrudRepository<CustomWorkflow, Long>,
    RevisionRepository<CustomWorkflow, Long, Integer> {

  Page<CustomWorkflow> findAllByActiveTrue(Pageable pageable);

  List<CustomWorkflow> findAllByActiveTrue();

  List<CustomWorkflow> findByNameAndActiveTrue(String name);

  @Query("update CustomWorkflow set active = false where id =?1")
  @Modifying
  void setActiveFalse(Long id);

}
