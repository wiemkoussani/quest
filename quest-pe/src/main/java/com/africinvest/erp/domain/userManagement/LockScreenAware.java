package com.africinvest.erp.domain.userManagement;

import org.springframework.security.core.userdetails.UserDetails;

public interface LockScreenAware extends UserDetails {
  boolean isLockScreenEnabled();
}
