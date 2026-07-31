package com.africinvest.migration.partitions.bloc21;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;

public class V1_160_0__updateAfricinvestEntitySummaryRelatedInvestorAfricInvestEntity extends
    BaseJavaMigration {


  private final FundRepository fundRepository = SpringUtility.getBean(
      FundRepository.class);
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class);

  @Override
  public void migrate(Context context) throws Exception {

    List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findByType(
        AfricinvestEntityEnumType.FUND);
    List<Fund> funds = fundRepository.findByIds(
        summaries.stream().map(summary -> summary.getId()).toList());
    List<Long> fundsIds = funds.stream().map(fund -> fund.getId()).toList();
    summaries.stream().filter(summary -> fundsIds.contains(summary.getId())).forEach(
        summary -> summary.setAfricinvestEntity(
            funds.stream().filter(fund -> fund.getId().equals(summary.getId()))
                .findFirst().get()));
    africinvestEntitySummaryRepository.saveAll(summaries);

  }
}
