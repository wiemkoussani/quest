package com.africinvest.migration.partitions.bloc71;

import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_347_0__changeInvestorOwnerToMultiple extends BaseJavaMigration {


  private final InvestorRepository investorRepository = SpringUtility.getBean(InvestorRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    investorRepository.findAll().forEach(investor -> {
      if (investor.getInvestorOwner() != null) {
        investor.getInvestorOwners().add(investor.getInvestorOwner());
      }
    });
  }
}
