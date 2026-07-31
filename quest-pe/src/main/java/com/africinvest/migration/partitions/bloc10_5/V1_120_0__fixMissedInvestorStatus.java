package com.africinvest.migration.partitions.bloc10_5;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.service.Investor.IInvestorService;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_120_0__fixMissedInvestorStatus extends BaseJavaMigration {

  private final InvestorRepository investorRepository = SpringUtility.getBean(
      InvestorRepository.class);

  private final IInvestorService investorService = SpringUtility.getBean(
      IInvestorService.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<Investor> investors = investorRepository.findByStatusIsNull();
    investors.forEach(investor -> investorService.updateInvestorStatus(investor.getId()));
  }
}
