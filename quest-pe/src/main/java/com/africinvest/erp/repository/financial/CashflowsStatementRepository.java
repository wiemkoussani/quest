package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.CashflowsStatement;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CashflowsStatementRepository
    extends CrudRepository<CashflowsStatement, Long>, JpaSpecificationExecutor<CashflowsStatement>,
    RevisionRepository<CashflowsStatement, Long, Integer> {

}
