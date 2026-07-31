package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.impactData.ImpactAccidents;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ImpactAccidentsRepository extends CrudRepository<ImpactAccidents, Long>,
    RevisionRepository<ImpactAccidents, Long, Integer> {

}
