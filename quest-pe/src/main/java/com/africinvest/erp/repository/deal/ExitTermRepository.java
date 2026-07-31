package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.ExitTerm;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ExitTermRepository extends CrudRepository<ExitTerm, Long>,
    RevisionRepository<ExitTerm, Long, Integer> {

  public ExitTerm findByDealId(Long dealId);

}
