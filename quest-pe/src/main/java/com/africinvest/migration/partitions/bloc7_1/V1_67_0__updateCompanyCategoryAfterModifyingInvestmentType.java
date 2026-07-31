package com.africinvest.migration.partitions.bloc7_1;

import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.ArrayList;
import java.util.List;

public class V1_67_0__updateCompanyCategoryAfterModifyingInvestmentType extends BaseJavaMigration {

  private final DealRepository dealRepository = SpringUtility.getBean(DealRepository.class);
  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<Long> dealCompaniesIds = new ArrayList<>();
    companyRepository.findByCategory(AfricinvestEntityCategoryEnum.OTHER).stream()
        .forEach(company -> {
          if (dealRepository.countDealByCompanyId(company.getId()) > 0) {
            company.setCategory(AfricinvestEntityCategoryEnum.DEAL);
            companyRepository.save(company);
            dealCompaniesIds.add(company.getId());
          }
        });
    africinvestEntitySummaryRepository.updateAESummaryCategoryByAE(AfricinvestEntityCategoryEnum.DEAL,
        dealCompaniesIds);
  }
}

