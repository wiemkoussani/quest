package com.africinvest.migration.partitions.bloc40;

import static com.africinvest.erp.enumerations.AfricinvestEntityEnumType.COMPANY;
import static com.africinvest.erp.enumerations.AfricinvestEntityEnumType.INVESTOR;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_234_0__fixCompanySummary extends BaseJavaMigration {

  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class
  );

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class
  );


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Company> companies = companyRepository.findAll();
    List<Long> ids = companies.stream().map(Company::getId).collect(Collectors.toList());
    List<AfricinvestEntitySummary> africinvestEntitySummaries = africinvestEntitySummaryRepository.findAllByIdIn(ids);
    africinvestEntitySummaries.forEach(africinvestEntitySummary -> {
      if (africinvestEntitySummary.getType() == INVESTOR) {
        africinvestEntitySummary.setCategory(AfricinvestEntityCategoryEnum.INVESTOR);
        africinvestEntitySummary.setType(COMPANY);
      }
    });
    africinvestEntitySummaryRepository.saveAll(africinvestEntitySummaries);
  }
}
