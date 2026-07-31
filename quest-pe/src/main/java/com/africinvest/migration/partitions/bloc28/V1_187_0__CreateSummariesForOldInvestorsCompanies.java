package com.africinvest.migration.partitions.bloc28;

import com.africinvest.erp.builder.AfricinvestEntitySummaryBuilder;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.ArrayList;
import java.util.List;

public class V1_187_0__CreateSummariesForOldInvestorsCompanies extends BaseJavaMigration {

  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository =
      SpringUtility.getBean(AfricinvestEntitySummaryRepository.class);

  @Override
  public void migrate(Context context) throws Exception {

    List<AfricinvestEntitySummary> companiesSummaries = new ArrayList<>();
    List<AfricinvestEntitySummary> investorsSummaries = africinvestEntitySummaryRepository.findByTypeAndCategoryAndActiveIsTrue(AfricinvestEntityEnumType.COMPANY, AfricinvestEntityCategoryEnum.INVESTOR);
    List<Long> investorsIds = investorsSummaries.stream().map(AfricinvestEntitySummary::getId).toList();

    List<Company> companies = companyRepository.findByInvestorIdIn(investorsIds);
    companies.forEach(company -> companiesSummaries.add(createAESummary(company)));
    africinvestEntitySummaryRepository.saveAll(companiesSummaries);

    investorsSummaries.forEach(sumr -> {
      sumr.setType(AfricinvestEntityEnumType.INVESTOR);
      sumr.setCategory(AfricinvestEntityCategoryEnum.COMPANY);
    });
    africinvestEntitySummaryRepository.saveAll(investorsSummaries);

  }

  private AfricinvestEntitySummary createAESummary(Company company) {
    return new AfricinvestEntitySummaryBuilder()
        .setId(company.getId())
        .setCategory(AfricinvestEntityCategoryEnum.INVESTOR)
        .setName(company.getShortName())
        .setType(AfricinvestEntityEnumType.COMPANY)
        .setSubType(company.getDynamicCompanyStatus().toString())
        .setAfricinvestEntity(company)
        .createAfricinvestEntitySummary();
  }
}
