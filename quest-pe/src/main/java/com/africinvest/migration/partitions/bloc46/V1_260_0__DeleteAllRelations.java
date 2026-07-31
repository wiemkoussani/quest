package com.africinvest.migration.partitions.bloc46;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.RelationRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_260_0__DeleteAllRelations extends BaseJavaMigration {


  private final RelationRepository relationRepository = SpringUtility.getBean(RelationRepository.class);
  private final InvestorRepository investorRepository = SpringUtility.getBean(InvestorRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Investor> investorList = investorRepository.findAll();
    investorList.forEach(investor -> {
      investor.getRelations().clear();
    });
    investorRepository.saveAll(investorList);
    relationRepository.deleteAll();
  }
}