package com.africinvest.migration.partitions.bloc14;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_135_0__updateAfricinvestEntitySummaryRelatedAfricInvestEntity extends
    BaseJavaMigration {


  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class);

  @Override
  public void migrate(Context context) throws Exception {

    List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findByType(
        AfricinvestEntityEnumType.COMPANY);
    List<Company> companies = companyRepository.findByIds(
        summaries.stream().map(summary -> summary.getId()).toList());
    List<Long> companiesIds = companies.stream().map(company -> company.getId()).toList();
    summaries.stream().filter(summary -> companiesIds.contains(summary.getId())).forEach(
        summary -> summary.setAfricinvestEntity(
            companies.stream().filter(company -> company.getId().equals(summary.getId()))
                .findFirst().get()));
    africinvestEntitySummaryRepository.saveAll(summaries);

  }
}
