package com.africinvest.migration.partitions.bloc12;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_124_0__addTagsAndPhoneAsOverviewFields extends BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<OverviewFields> fieldsToSave = new ArrayList<>();
    List<OverviewFields> tags = overviewFieldsRepository.findOverviewFieldsByMandatoryFieldsEnum(
        MandatoryFieldsEnum.AboutCompany_tags);
    OverviewFields tag;
    if (tags.isEmpty()) {
      tag = new OverviewFields();
    } else {
      tag = tags.get(0);
    }
    tag.setLabel("Tags");
    tag.setLastModification(new Date());
    tag.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_tags);
    tag.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION);
    fieldsToSave.add(tag);

    OverviewFields phone = new OverviewFields();
    phone.setLabel("Phone");
    phone.setLabelKey("CONTACTS.PHONE");
    phone.setLastModification(new Date());
    phone.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_phone);
    phone.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION);
    fieldsToSave.add(phone);

    overviewFieldsRepository.saveAll(fieldsToSave);
  }
}
