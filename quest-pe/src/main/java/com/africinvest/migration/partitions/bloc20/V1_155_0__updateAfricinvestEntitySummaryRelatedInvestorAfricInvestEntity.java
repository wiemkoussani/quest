package com.africinvest.migration.partitions.bloc20;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;

public class V1_155_0__updateAfricinvestEntitySummaryRelatedInvestorAfricInvestEntity extends
    BaseJavaMigration {


  private final InvestorRepository investorRepository = SpringUtility.getBean(
      InvestorRepository.class);
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class);

  @Override
  public void migrate(Context context) throws Exception {

    List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findByType(
        AfricinvestEntityEnumType.COMPANY);
    List<Investor> Investors = investorRepository.findByIds(
        summaries.stream().map(summary -> summary.getId()).toList());
    List<Long> investorsIds = Investors.stream().map(company -> company.getId()).toList();
    summaries.stream().filter(summary -> investorsIds.contains(summary.getId())).forEach(
        summary -> summary.setAfricinvestEntity(
            Investors.stream().filter(company -> company.getId().equals(summary.getId()))
                .findFirst().get()));
    africinvestEntitySummaryRepository.saveAll(summaries);

  }
}
