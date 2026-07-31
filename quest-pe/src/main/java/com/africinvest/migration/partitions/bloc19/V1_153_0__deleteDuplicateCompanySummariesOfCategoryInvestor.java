package com.africinvest.migration.partitions.bloc19;

import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_153_0__deleteDuplicateCompanySummariesOfCategoryInvestor extends BaseJavaMigration {

  private final InvestorRepository investorRepository =
      SpringUtility.getBean(InvestorRepository.class);
  private final AfricinvestEntitySummaryRepository summaryRepository =
      SpringUtility.getBean(AfricinvestEntitySummaryRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    //Delete the summaries with the companies ids related to the investors
    summaryRepository.deleteAllById(investorRepository.getRelatedCompaniesIds());
  }

}
