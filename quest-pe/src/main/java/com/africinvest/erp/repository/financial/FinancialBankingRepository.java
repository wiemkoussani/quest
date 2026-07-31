package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.financial.FinancialBanking;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface FinancialBankingRepository
    extends CrudRepository<FinancialBanking, Long>, FinancialBankingRepositoryCustom {

  public List<FinancialBanking> findAll();

}
