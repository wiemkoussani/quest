package com.africinvest.migration.partitions.bloc58;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_300_0__addDealToFundCashFlow extends BaseJavaMigration {

  private final FundCashflowRepository fundCashflowRepository = SpringUtility.getBean(
      FundCashflowRepository.class);
  private final DealRepository dealRepository = SpringUtility.getBean(
      DealRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<FundCashflow> fundCashFlowList = fundCashflowRepository.findAll();
    for (FundCashflow fundCashflow : fundCashFlowList) {
      if (fundCashflow.getCompany() != null && fundCashflow.getFund() != null) {
        Long companyId = fundCashflow.getCompany().getId();
        Long fundId = fundCashflow.getFund().getId();
        Deal deal = dealRepository.findDealByFundIdAndCompanyId(fundId, companyId);
        if (deal != null) {
          fundCashflow.setDeal(deal);
        }
        fundCashflowRepository.save(fundCashflow);
      }
    }
  }

}
