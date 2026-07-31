package com.africinvest.migration.partitions.bloc94;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Set;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_432_0__changeFundManagementCompanyToCompanyOnly extends BaseJavaMigration {


  private final FundRepository fundRepository = SpringUtility.getBean(
      FundRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    fundRepository.findAll().forEach(this::migrateFund);
  }

  public void migrateFund(Fund fund) {
    Set<AfricinvestEntity> companySet = fund.getManagementCompany().stream().map(this::getCompany).collect(Collectors.toSet());
    fund.setManagementCompany(companySet);
    fundRepository.save(fund);
  }

  public Company getCompany(AfricinvestEntity africinvestEntity) {
    if (africinvestEntity instanceof Company company) {
      return company;
    } else if (africinvestEntity instanceof Investor investor) {
      AfricinvestEntity entity = investor.getInvestorEntity().getAfricinvestEntity();
      if (entity instanceof Company company) {
        return company;
      }
    }
    System.out.println("africinvestEntity Id :" + africinvestEntity.getId());
    System.out.println("africinvestEntity type :" + africinvestEntity.getEntityType());
    System.out.println("africinvestEntity subtype :" + africinvestEntity.getEntitySubType());
    throw new RuntimeException("Management Company Should be Investor Or Company");
  }

}
