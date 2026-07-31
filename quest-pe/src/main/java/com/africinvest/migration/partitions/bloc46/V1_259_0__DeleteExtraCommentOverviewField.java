package com.africinvest.migration.partitions.bloc46;

import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_259_0__DeleteExtraCommentOverviewField extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(OverviewFieldsRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<MandatoryFieldsEnum> mandatoryFieldsEnumList = new ArrayList<>();
    mandatoryFieldsEnumList.add(MandatoryFieldsEnum.AboutDeal_comment);
    mandatoryFieldsEnumList.add(MandatoryFieldsEnum.AboutDeal_comments);
    overviewFieldsRepository.findByLabelAndMandatoryFieldsEnumIn("Comment", mandatoryFieldsEnumList)
        .forEach(overviewFieldsRepository::delete);
  }
}
