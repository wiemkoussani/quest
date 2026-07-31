package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.ProcessChecklistDefinition;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProcessChecklistDefinitionRepository extends
    JpaRepository<ProcessChecklistDefinition, Long> {

  List<ProcessChecklistDefinition> findByChecklistInstanceNotNull();

}
