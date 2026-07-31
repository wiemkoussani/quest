package com.africinvest.erp.repository.receivable;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.receivable.ReceivableAndInvestmentCashflowTypeMatching;
import org.springframework.data.repository.CrudRepository;

public interface ReceivableAndInvestmentCashflowTypeMatchingRepository
    extends CrudRepository<ReceivableAndInvestmentCashflowTypeMatching, Long> {

  public ReceivableAndInvestmentCashflowTypeMatching findByTypeAndPayableFalse(Parameter type);

  public ReceivableAndInvestmentCashflowTypeMatching findByTypeAndPayableTrue(Parameter type);

}
