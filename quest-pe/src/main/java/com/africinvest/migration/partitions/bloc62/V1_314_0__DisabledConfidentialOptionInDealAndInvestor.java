package com.africinvest.migration.partitions.bloc62;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_314_0__DisabledConfidentialOptionInDealAndInvestor extends BaseJavaMigration {

  private final DealRepository dealRepository = SpringUtility.getBean(DealRepository.class);
  private final InvestorRepository investorRepository = SpringUtility.getBean(InvestorRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    updateDealConfidential();
    updateInvestorConfidential();
  }

  public void updateDealConfidential() {
    List<Deal> deals = dealRepository.findAll();
    deals.forEach(deal -> {
      deal.setConfidential(false);
    });
    dealRepository.saveAll(deals);
  }

  public void updateInvestorConfidential() {
    List<Investor> investors = investorRepository.findAll();
    investors.forEach(investor -> {
      investor.setConfidential(false);
    });
    investorRepository.saveAll(investors);
  }

}
