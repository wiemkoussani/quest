package com.africinvest.migration.partitions.bloc87;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_411_0__setInvestorAndInvestorVehicleFullAddress extends BaseJavaMigration {


  private final InvestorRepository investorRepository = SpringUtility.getBean(
      InvestorRepository.class);
  private final InvestorVehicleRepository investorVehicleRepository = SpringUtility.getBean(
      InvestorVehicleRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    investorRepository.findAll().forEach(this::setFullAddress);
  }

  public void setFullAddress(Investor investor) {
    if (!investor.getAddresses().isEmpty()) {
      investor.setFullAddress(investor.getAddresses().get(0));
    }
  }
}
