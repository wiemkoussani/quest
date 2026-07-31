package com.africinvest.migration.partitions.bloc96;

import com.africinvest.erp.domain.userManagement.PasswordHistory;
import com.africinvest.erp.enumerations.PasswordStatusEnum;
import com.africinvest.erp.enumerations.UserAccountStatusEnum;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_441_0__setUserAccountAndPasswordStatus extends BaseJavaMigration {

  private final AIUserRepository aiUserRepository = SpringUtility.getBean(
      AIUserRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    aiUserRepository.findAll().forEach(user -> {
      boolean logged = user.getLastLoginDate() != null || user.getLastActivity() != null;
      if (user.getAccountStatus() == null) {
        user.setAccountStatus(
            logged ? UserAccountStatusEnum.ACCOUNT_ACTIVATED : UserAccountStatusEnum.ACCOUNT_CREATED);
      }
      PasswordHistory passwordHistory = user.getActivePasswordHistory();
      if (passwordHistory.getPasswordStatus() == null) {
        passwordHistory.setPasswordStatus(
            logged ? PasswordStatusEnum.DEFAULT_PASSWORD_CHANGED : PasswordStatusEnum.DEFAULT_PASSWORD_GENERATED);

      }
    });
  }


}
