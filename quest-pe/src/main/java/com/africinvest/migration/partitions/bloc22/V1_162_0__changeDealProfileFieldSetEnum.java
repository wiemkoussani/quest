package com.africinvest.migration.partitions.bloc22;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldTypeEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;

import static com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE;
import static com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE_ALL;

public class V1_162_0__changeDealProfileFieldSetEnum extends
    BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<OverviewFields> overviewFieldsList = overviewFieldsRepository.findAllByRelatedFieldSetEnum(
        DEAL_PROFILE_ALL);
    overviewFieldsList.stream().forEach(overviewField ->
    {
      overviewField.setRelatedFieldSetEnum(DEAL_PROFILE);
      if (
          overviewField.getMandatoryFieldsEnum()
              .equals(MandatoryFieldsEnum.AboutDeal_cashInAmount)
              ||
              overviewField.getMandatoryFieldsEnum()
                  .equals(MandatoryFieldsEnum.AboutDeal_cashOutAmount) ||
              overviewField.getMandatoryFieldsEnum()
                  .equals(MandatoryFieldsEnum.AboutCompany_anticipatedOwnership)
      ) {
        overviewField.setOverviewFieldType(OverviewFieldTypeEnum.PRIMARY);
      } else {
        overviewField.setOverviewFieldType(OverviewFieldTypeEnum.SECONDARY);
      }
    });

  }
}
