package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.TeamDefinition;
import com.africinvest.erp.enumerations.TeamDefinitionMembershipEnum;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface TeamDefinitionRepository extends CrudRepository<TeamDefinition, Long>,
    RevisionRepository<TeamDefinition, Long, Integer> {
  // public TeamDefinition findFirst1ByOrderByCreationDateDesc();

  TeamDefinition findFirst1ByRelatedToOrderByCreationDateDesc(
      TeamDefinitionMembershipEnum relatedTo);

  Page<TeamDefinition> findAllByRelatedToOrderByCreationDateDesc(
      TeamDefinitionMembershipEnum relatedTo, Pageable pageable);

  List<TeamDefinition> findAllByRelatedToOrderByCreationDateDesc(
      TeamDefinitionMembershipEnum relatedTo);

}
