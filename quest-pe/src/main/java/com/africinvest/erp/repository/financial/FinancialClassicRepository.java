package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.FinancialClassic;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface FinancialClassicRepository
    extends CrudRepository<FinancialClassic, Long>, FinancialClassicRepositoryCustom {

  public List<FinancialClassic> findAll();

}
