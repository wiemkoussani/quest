package com.africinvest.migration.partitions.bloc85;

import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_402_0__changeCompanystatusToNoneForNonDealCompanies extends BaseJavaMigration {

  private final CompanyRepository companyRepository = SpringUtility.getBean(CompanyRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {

    companyRepository.findByCategoryNot(AfricinvestEntityCategoryEnum.DEAL).forEach(company -> {
      company.setDynamicCompanyStatus(
          CompanyDynamicStatusEnum.NONE);
    });
  }
}
