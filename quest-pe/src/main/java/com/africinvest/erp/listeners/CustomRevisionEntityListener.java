package com.africinvest.erp.listeners;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.envers.RevisionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@Scope(proxyMode = ScopedProxyMode.TARGET_CLASS)
@RequiredArgsConstructor
public class CustomRevisionEntityListener implements RevisionListener {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  @Lazy
  private final AIUserRepository aiUserRepository;

  @Override
  public void newRevision(Object revisionEntity) {
    CustomRevisionEntity customRevisionEntity = (CustomRevisionEntity) revisionEntity;
    try {
      Authentication auth = SecurityContextHolder.getContext().getAuthentication();
      if (auth != null && auth.isAuthenticated()) {
        customRevisionEntity.setUser(aiUserRepository.findByLogin(auth.getName()));
      }
    } catch (Exception ex) {
      logger.error("An error occurred setting revision user", ex);
    }
  }
}
