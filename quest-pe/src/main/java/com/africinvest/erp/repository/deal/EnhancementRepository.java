package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.Enhancement;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface EnhancementRepository extends CrudRepository<Enhancement, Long>,
    RevisionRepository<Enhancement, Long, Integer> {

}
