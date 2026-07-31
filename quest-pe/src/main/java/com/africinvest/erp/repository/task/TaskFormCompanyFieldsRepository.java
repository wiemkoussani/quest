package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.workflow.TaskFormCompanyFields;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskFormCompanyFieldsRepository extends
    CrudRepository<TaskFormCompanyFields, Long>,
    RevisionRepository<TaskFormCompanyFields, Long, Integer> {

}
