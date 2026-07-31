package com.africinvest.migration.partitions.bloc9_2;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_94_0__updateDropboxLinkFemaleLedandYouthLedFieldset extends
    BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<OverviewFields> fieldsToSave = new ArrayList<>();
    /** 71-sql **/
    OverviewFields dropboxLink = overviewFieldsRepository.findByLabel("Dropbox Link");
    dropboxLink.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_OTHER_INFORMATION);
    fieldsToSave.add(dropboxLink);

    OverviewFields femaleLed = overviewFieldsRepository.findByLabel("Female Led");
    femaleLed.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_OTHER_INFORMATION);
    fieldsToSave.add(femaleLed);

    OverviewFields youthLed = overviewFieldsRepository.findByLabel("Youth Led");
    youthLed.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_OTHER_INFORMATION);
    fieldsToSave.add(youthLed);

    /** **/

    /** 73-sql **/
    overviewFieldsRepository.findByLabelKeyIn(
            Arrays.asList("DEAL.PRE_MONEY_VALUATION", "FIELDS.POST_MONEY_VALUATION")).stream()
        .forEach(field -> {
          field.setRelatedFieldSetEnum(
              OverviewFieldRelatedFieldSetEnum.DEAL_MULTIPLES_AT_ENTRY);
          fieldsToSave.add(field);
        });
    /** **/

    /** 74**/
    OverviewFields allocationCriteria = overviewFieldsRepository.findByLabel("Allocation Criteria");
    allocationCriteria.setVisibilityKey("editDealCompanyOverview.allocationCriteria");
    fieldsToSave.add(allocationCriteria);

    OverviewFields singleMultipleCountry = overviewFieldsRepository.findByLabel(
        "Single or Multi country investment");
    singleMultipleCountry.setVisibilityKey("editDealCompanyOverview.singleCountryInvestment");
    fieldsToSave.add(singleMultipleCountry);
    /** **/

    /** 75**/
    OverviewFields cashout = overviewFieldsRepository.findByLabel("Cash Out (in FCY)");
    cashout.setLabelKey("DEAL_AND_COMPANY.CASH_OUT");
    fieldsToSave.add(cashout);
    /** **/

    overviewFieldsRepository.saveAll(fieldsToSave);
  }
}
