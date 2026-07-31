package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.impactData.ImpactDataIndicator;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ImpactDataIndicatorRepository extends CrudRepository<ImpactDataIndicator, Long>,
    RevisionRepository<ImpactDataIndicator, Long, Integer> {

}
