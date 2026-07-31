package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.DealStatus;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface DealStatusRepository extends CrudRepository<DealStatus, Long>,
    RevisionRepository<DealStatus, Long, Integer> {

}
