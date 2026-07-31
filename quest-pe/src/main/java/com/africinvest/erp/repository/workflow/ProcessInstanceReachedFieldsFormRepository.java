package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.ProcessInstanceReachedFieldsForm;
import com.africinvest.erp.enumerations.ProcessInstanceFieldsFormStateEnum;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ProcessInstanceReachedFieldsFormRepository extends
    CrudRepository<ProcessInstanceReachedFieldsForm, Long>,
    RevisionRepository<ProcessInstanceReachedFieldsForm, Long, Integer> {

  List<ProcessInstanceReachedFieldsForm> findAllByState(ProcessInstanceFieldsFormStateEnum state);

}
