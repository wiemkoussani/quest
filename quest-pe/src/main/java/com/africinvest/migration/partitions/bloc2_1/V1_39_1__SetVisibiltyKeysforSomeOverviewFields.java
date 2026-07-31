package com.africinvest.migration.partitions.bloc2_1;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_39_1__SetVisibiltyKeysforSomeOverviewFields extends BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<OverviewFields> fieldsToSave = new ArrayList<>();
    OverviewFields potentialFollowOnFcy = overviewFieldsRepository.findByLabel(
        "Potential Follow-on Invest.(In FCY)");
    potentialFollowOnFcy.setVisibilityKey("dealCompanyDashboard.potentialFollowOnFcy");
    fieldsToSave.add(potentialFollowOnFcy);

    OverviewFields IndicativeShareholding = overviewFieldsRepository.findByLabel(
        "Indicative Shareholding");
    IndicativeShareholding.setVisibilityKey("dealCompanyDashboard.indicativeShareholding");
    fieldsToSave.add(IndicativeShareholding);

    OverviewFields SoughtTransaction = overviewFieldsRepository.findByLabel("Sought transaction");
    SoughtTransaction.setVisibilityKey("dealCompanyDashboard.soughtTransaction");
    fieldsToSave.add(SoughtTransaction);

    OverviewFields SourcingContext = overviewFieldsRepository.findByLabel("Sourcing Context");
    SourcingContext.setVisibilityKey("dealCompanyDashboard.sourcingContext");
    fieldsToSave.add(SourcingContext);

    OverviewFields turnover = overviewFieldsRepository.findByLabel("Turnover");
    turnover.setVisibilityKey("dealCompanyDashboard.Turnover");
    fieldsToSave.add(turnover);

    overviewFieldsRepository.saveAll(fieldsToSave);


  }
}
