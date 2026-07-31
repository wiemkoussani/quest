package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.FinancialInsurance;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface FinancialInsuranceRepository
    extends CrudRepository<FinancialInsurance, Long>, FinancialInsuranceRepositoryCustom {

  public List<FinancialInsurance> findAll();

}
