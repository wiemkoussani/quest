package com.africinvest.migration.partitions.bloc64;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_319_0__fixDealAndFundForReceivable extends BaseJavaMigration {

  private final ReceivableRepository receivableRepository = SpringUtility.getBean(ReceivableRepository.class);
  private final DealRepository dealRepository = SpringUtility.getBean(DealRepository.class);
  private final FundRepository fundRepository = SpringUtility.getBean(FundRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<Receivable> receivables = receivableRepository.findAll();
    for (Receivable receivable : receivables) {
      Deal deal;
      Fund fund;
      if (receivable.getPayer() != null && receivable.getBeneficiary() != null) {
        if (receivable.isPayable()) {
          deal = dealRepository.findDealByFundIdAndCompanyId(receivable.getPayer().getId(), receivable.getBeneficiary().getId());
          fund = fundRepository.findById(receivable.getPayer().getId()).orElse(null);
        } else {
          deal = dealRepository.findDealByFundIdAndCompanyId(receivable.getBeneficiary().getId(), receivable.getPayer().getId());
          fund = fundRepository.findById(receivable.getBeneficiary().getId()).orElse(null);
        }
        if (deal != null) {
          receivable.setDeal(deal);
        }
        if (fund != null) {
          receivable.setFund(fund);
        }
      }
      receivableRepository.save(receivable);
    }
  }
}
