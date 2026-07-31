package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.ComprehensiveIncomeStatement;
import java.util.Date;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ComprehensiveIncomeStatementRepository extends
    CrudRepository<ComprehensiveIncomeStatement, Long>,
    JpaSpecificationExecutor<ComprehensiveIncomeStatement>,
    RevisionRepository<ComprehensiveIncomeStatement, Long, Integer> {

  ComprehensiveIncomeStatement findTopByFund_IdAndIssueDateBetweenOrderByIssueDateDesc(Long fundId,
      Date start, Date end);

}
