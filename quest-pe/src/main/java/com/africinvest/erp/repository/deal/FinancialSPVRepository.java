package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.FinancialSPV;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface FinancialSPVRepository extends CrudRepository<FinancialSPV, Long>,
    RevisionRepository<FinancialSPV, Long, Integer> {

}
