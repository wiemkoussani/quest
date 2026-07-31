package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.workflow.TaskFormFields;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskFormFieldsRepository extends CrudRepository<TaskFormFields, Long>,
        RevisionRepository<TaskFormFields, Long, Integer> {

    List<TaskFormFields> findAll();

}
