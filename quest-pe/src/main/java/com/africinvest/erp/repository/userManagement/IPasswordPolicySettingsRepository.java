package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.PasswordPolicySettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface IPasswordPolicySettingsRepository extends JpaRepository<PasswordPolicySettings, Long>, RevisionRepository<PasswordPolicySettings, Long, Long> {
}
