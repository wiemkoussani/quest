package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.impactData.ImpactDataIndicatorValue;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ImpactDataIndicatorValueRepository extends
    CrudRepository<ImpactDataIndicatorValue, Long>,
    RevisionRepository<ImpactDataIndicatorValue, Long, Integer> {

}
