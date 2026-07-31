package com.africinvest.migration.partitions.bloc28;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_185_0__updateOldInvestorsINvestorEntityWithTheirCompany extends BaseJavaMigration {

  private final InvestorRepository investorRepository = SpringUtility.getBean(
      InvestorRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<Investor> investors = investorRepository.findAll();
    investors.forEach(investor -> {
      investor
          .setInvestorEntity(investor.getCompany().getSummary());
      investor.setInvestorEntityType(AfricinvestEntityEnumType.COMPANY);
    });
    investorRepository.saveAll(investors);
  }
}
