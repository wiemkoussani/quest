package com.africinvest.migration.partitions.bloc1_8;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_26_0__AddGlobalFund extends BaseJavaMigration {

  private final FundRepository fundRepository = SpringUtility.getBean(FundRepository.class);


  @Override
  public void migrate(Context context) throws Exception {

    List<Fund> globalFunds = fundRepository.findByGlobalTrue();
    if (globalFunds.isEmpty()) {
      Fund fund = new Fund();
      fund.setName("Global Fund");
      fund.setShortName("Global Fund");
      fund.setGlobal(true);
      fundRepository.save(fund);
    }
  }
}
