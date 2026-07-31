package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.ProcessInstanceReachedCheckList;
import com.africinvest.erp.enumerations.ProcessInstanceChecklistStateEnum;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProcessInstanceReachedChecklistRepository extends
    CrudRepository<ProcessInstanceReachedCheckList, Long>,
    RevisionRepository<ProcessInstanceReachedCheckList, Long, Integer> {

  List<ProcessInstanceReachedCheckList> findAllByState(ProcessInstanceChecklistStateEnum state);


}
