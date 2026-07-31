package com.africinvest.migration.partitions.bloc68;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.PasswordHistory;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.IPasswordHistoryRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class V1_338_0__MigrateUsersPasswordsToPasswordHistoryList extends BaseJavaMigration {

  private final AIUserRepository userRepository = SpringUtility.getBean(AIUserRepository.class);
  private final IPasswordHistoryRepository passwordHistoryRepository = SpringUtility.getBean(IPasswordHistoryRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    if(this.isPasswordHistoryTableEmpty()) {
      List<PasswordHistory> passwordHistoryList = new ArrayList<>();
      List<AIUser> users = this.getAllUsers();
      users.forEach(user -> {
        PasswordHistory savedPasswordHistory = this.savePasswordHistory(this.createPasswordHistory(user));
        user.getPasswords().add(savedPasswordHistory);
      });
    }
  }

  private List<AIUser> getAllUsers() {
    return userRepository.findAll();
  }

  private PasswordHistory createPasswordHistory(AIUser user) {
    return new PasswordHistory(
        user.getPassword(),
        true,
        user.getPasswordStatus(),
        user.isMustChangedPassword(),
        new Date(),
        user);
  }

  private boolean isPasswordHistoryTableEmpty(){
    return this.passwordHistoryRepository.count() == 0;
  }

  private PasswordHistory savePasswordHistory(PasswordHistory passwordHistory) {
    return passwordHistoryRepository.save(passwordHistory);
  }
}
