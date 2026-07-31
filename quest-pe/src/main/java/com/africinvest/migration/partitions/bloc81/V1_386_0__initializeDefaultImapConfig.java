package com.africinvest.migration.partitions.bloc81;

import com.africinvest.erp.domain.crm.MailConfiguration;
import com.africinvest.erp.repository.crm.MailConfigurationRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_386_0__initializeDefaultImapConfig extends BaseJavaMigration {

  private final MailConfigurationRepository mailConfigurationRepository = SpringUtility.getBean(
      MailConfigurationRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    MailConfiguration mailConfiguration = mailConfigurationRepository.findFirstMailConfigurationById();
    if (mailConfiguration != null) {
      mailConfiguration.setDefaultConfig(true);
    }
    mailConfigurationRepository.save(mailConfiguration);
  }
}
