package com.africinvest.migration.partitions.bloc8;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Date;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_83_0__addInvestmentEntityToOverviewFields extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<OverviewFields> investmentEntities = overviewFieldsRepository.findOverviewFieldsByMandatoryFieldsEnum(
        MandatoryFieldsEnum.AboutDeal_investmentEntity);
    OverviewFields investmentEntity;
    if (investmentEntities.isEmpty()) {
      investmentEntity = new OverviewFields();
    } else {
      investmentEntity = investmentEntities.get(0);
    }
    investmentEntity.setLabel("Investment entity");
    investmentEntity.setLastModification(new Date());
    investmentEntity.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_investmentEntity);
    investmentEntity.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
    investmentEntity.setVisibilityKey("dealCompanyDashboard.investmentEntity");
    overviewFieldsRepository.save(investmentEntity);
  }

}
