package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.Incident;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface IncidentRepository extends CrudRepository<Incident, Long>,
    RevisionRepository<Incident, Long, Integer> {

}
