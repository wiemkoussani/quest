package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.DynamicLifeCycle;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface DynamicLifeCycleRepository extends GenericDeleteRepository<DynamicLifeCycle, Long>,
        RevisionRepository<DynamicLifeCycle, Long, Integer> {

}
