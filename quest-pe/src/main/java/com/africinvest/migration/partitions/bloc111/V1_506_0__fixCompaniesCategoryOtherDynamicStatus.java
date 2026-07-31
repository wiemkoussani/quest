package com.africinvest.migration.partitions.bloc111;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_506_0__fixCompaniesCategoryOtherDynamicStatus extends BaseJavaMigration {

  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Company> companies = companyRepository.findByCategory(AfricinvestEntityCategoryEnum.OTHER);

    List<Company> companiesCategoryOtherWithDynamicStatusNotNone = new ArrayList<>(companies.stream().filter(company ->
        !company.getDynamicCompanyStatus().equals(CompanyDynamicStatusEnum.NONE)).collect(Collectors.toList()));

    companiesCategoryOtherWithDynamicStatusNotNone.forEach(company -> {
      company.setDynamicCompanyStatus(CompanyDynamicStatusEnum.NONE);
    });
    companyRepository.saveAll(companiesCategoryOtherWithDynamicStatusNotNone);
  }
}
