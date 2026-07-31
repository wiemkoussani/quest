package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.DeliverablePeriodIdentifier;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface DeliverablePeriodIdentifierRepository extends
    CrudRepository<DeliverablePeriodIdentifier, Long>,
    RevisionRepository<DeliverablePeriodIdentifier, Long, Integer> {

  DeliverablePeriodIdentifier findFirstByScenarioPeriodIdentifier(String identifier);
}
