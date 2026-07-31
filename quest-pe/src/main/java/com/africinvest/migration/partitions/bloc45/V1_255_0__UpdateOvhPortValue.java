package com.africinvest.migration.partitions.bloc45;

import com.africinvest.erp.domain.crm.MailConfiguration;
import com.africinvest.erp.repository.crm.MailConfigurationRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_255_0__UpdateOvhPortValue extends BaseJavaMigration {

  private final MailConfigurationRepository mailConfigurationRepository = SpringUtility.getBean(
      MailConfigurationRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    MailConfiguration ovhMailConfiguration1 = mailConfigurationRepository.findByDomain("OVH");
    if (ovhMailConfiguration1 != null) {
      ovhMailConfiguration1.setPort(587);
      mailConfigurationRepository.save(ovhMailConfiguration1);
    }
  }
}