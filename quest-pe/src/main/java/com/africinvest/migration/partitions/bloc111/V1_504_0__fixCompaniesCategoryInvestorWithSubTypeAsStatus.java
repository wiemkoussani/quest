package com.africinvest.migration.partitions.bloc111;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_504_0__fixCompaniesCategoryInvestorWithSubTypeAsStatus extends BaseJavaMigration {

  private final List<String> companyDynamicStatusValues = Arrays.stream(CompanyDynamicStatusEnum.values())
      .map(Enum::name)
      .collect(Collectors.toList());

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class);

  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<AfricinvestEntitySummary> summaries =
        africinvestEntitySummaryRepository.findByTypeAndCategoryAndActiveIsTrue(AfricinvestEntityEnumType.COMPANY,
            AfricinvestEntityCategoryEnum.INVESTOR);

    List<Long> ids = summaries.stream()
        .map(AfricinvestEntitySummary::getId)
        .toList();

    List<Company> companies = companyRepository.findAllByIdIn(ids);

    Map<Long, Company> companyMap = companies.stream()
        .collect(Collectors.toMap(Company::getId, c -> c));

    summaries.forEach(summary -> {
      Company company = companyMap.get(summary.getId());
      if (company != null && companyDynamicStatusValues.contains(summary.getSubType())) {
        summary.setSubType(company.getType().getValue());
      }
    });
  }
}
