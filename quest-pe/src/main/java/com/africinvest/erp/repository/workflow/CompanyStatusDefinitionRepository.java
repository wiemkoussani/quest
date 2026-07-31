package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.CompanyStatusDefinition;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CompanyStatusDefinitionRepository extends
    CrudRepository<CompanyStatusDefinition, Long>,
    RevisionRepository<CompanyStatusDefinition, Long, Integer> {

  CompanyStatusDefinition findFirst1ByOrderByCreationDateDesc();

  @Query("select c from CompanyStatusDefinition c order by c.creationDate DESC")
  List<CompanyStatusDefinition> findAllByOrderByCreationDateDesc();

}
