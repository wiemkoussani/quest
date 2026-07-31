package com.africinvest.migration.partitions.bloc11;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import java.util.Optional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_122_0__updateFundraisingSummariesWithNullName extends BaseJavaMigration {

  private final AfricinvestEntitySummaryRepository entitySummaryRepository =
      SpringUtility.getBean(AfricinvestEntitySummaryRepository.class);

  private final FundRaisingRepository fundRaisingRepository =
      SpringUtility.getBean(FundRaisingRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<AfricinvestEntitySummary> fundRaisingSummaries = entitySummaryRepository
        .findByType(AfricinvestEntityEnumType.FUNDRAISING);

    fundRaisingSummaries.forEach(summary -> {
      if (summary.getName().contains("null")) {
        Optional<FundRaising> byId = fundRaisingRepository.findById(summary.getId());
        if (byId.isPresent()) {
          String investorName = byId.get().getInvestor().getInvestorEntity().getName();
          String name = byId.get().getFundName().getShortName()
              + "_"
              + investorName;
          summary.setName(name);
        }

      }
    });
  }

}
