package com.africinvest.migration.partitions.bloc39;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class V1_228_0__migrateCompanyGrantCategoryAndNameAndShortName extends BaseJavaMigration {

  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class);

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<Company> grantCompanies = companyRepository.findByCategory(AfricinvestEntityCategoryEnum.GRANT);
    List<AfricinvestEntitySummary> grantAESumCompanies = africinvestEntitySummaryRepository.findByCategory(AfricinvestEntityCategoryEnum.GRANT);
    Parameter otherCompanyType = parameterRepository.findByTypeAndValue(ParameterTypeEnum.OTHER_COMPANY_TYPE, "Other");
    if (otherCompanyType != null) {
      grantCompanies.forEach(company -> {
        company.setCategory(AfricinvestEntityCategoryEnum.OTHER);
        company.setType(otherCompanyType);
        company.setHasGrant(true);
        company.setName(company.getName() + "-" + company.getUniqueIdentifier());
        company.setShortName(company.getShortName() + "-" + company.getUniqueIdentifier());
      });
      grantAESumCompanies.forEach(africinvestEntitySummary -> {
        africinvestEntitySummary.setCategory(AfricinvestEntityCategoryEnum.OTHER);
        africinvestEntitySummary.setType(AfricinvestEntityEnumType.COMPANY);
        africinvestEntitySummary.setName(africinvestEntitySummary.getName() + "-" + ((Company) africinvestEntitySummary.getAfricinvestEntity()).getUniqueIdentifier());
      });
    }
  }
}
