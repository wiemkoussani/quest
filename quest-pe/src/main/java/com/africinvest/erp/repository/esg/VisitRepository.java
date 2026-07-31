package com.africinvest.erp.repository.esg;

import com.africinvest.erp.domain.esg.Visit;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface VisitRepository extends CrudRepository<Visit, Long>,
    RevisionRepository<Visit, Long, Integer> {

}
