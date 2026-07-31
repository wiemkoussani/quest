package com.africinvest.migration.partitions.bloc31;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.migration.SpringUtility;
import java.util.HashSet;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_197_0__migrateDataFromAuditorToAuditorslIstInCompany extends BaseJavaMigration {


  private final CompanyRepository summaryRepository = SpringUtility.getBean(
      CompanyRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<Company> allCompanies = summaryRepository.findAll();
    allCompanies.forEach(company -> {
      if (company.getAuditorsList() == null) {
        company.setAuditorsList(new HashSet<>());
      }
      if (company.getAuditors() != null) {
        company.getAuditorsList().add(company.getAuditors());
      }
    });

  }
}
