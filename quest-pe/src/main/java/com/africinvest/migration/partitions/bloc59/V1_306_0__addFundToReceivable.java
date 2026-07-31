package com.africinvest.migration.partitions.bloc59;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_306_0__addFundToReceivable extends BaseJavaMigration {

  private final ReceivableRepository receivableRepository = SpringUtility.getBean(ReceivableRepository.class);
  private final FundRepository fundRepository = SpringUtility.getBean(FundRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<Receivable> receivables = receivableRepository.findAll();
    for (Receivable receivable : receivables) {
      if (receivable.getBeneficiary() != null && receivable.getPayer() != null) {
        Long fundId;
        fundId = !receivable.isPayable() ? receivable.getBeneficiary().getId() : receivable.getPayer().getId();
        Fund fund = fundRepository.findById(fundId).orElse(null);
        if (fund == null) {
          AfricinvestEntity beneficiary = receivable.getBeneficiary();
          AfricinvestEntity payer = receivable.getPayer();
          receivable.setPayer(beneficiary);
          receivable.setBeneficiary(payer);
          fundId = !receivable.isPayable() ? receivable.getBeneficiary().getId() : receivable.getPayer().getId();
          fund = fundRepository.findById(fundId).orElse(null);
        }
        receivable.setFund(fund);
        receivableRepository.save(receivable);
      }
    }
  }
}
