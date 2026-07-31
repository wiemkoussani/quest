package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.FinancialStatement;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface FinancialStatementRepository extends GenericDeleteRepository<FinancialStatement, Long>,
    RevisionRepository<FinancialStatement, Long, Integer> {

  public void deleteByFund(Fund fund);

}
