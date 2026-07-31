package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.FinancialPositionStatement;
import java.util.Date;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface FinancialPositionStatementRepository
    extends CrudRepository<FinancialPositionStatement, Long>,
    JpaSpecificationExecutor<FinancialPositionStatement>,
    RevisionRepository<FinancialPositionStatement, Long, Integer> {

  FinancialPositionStatement findTopByFund_IdAndIssueDateBetweenOrderByIssueDateDesc(Long fundId,
      Date start, Date end);
}
