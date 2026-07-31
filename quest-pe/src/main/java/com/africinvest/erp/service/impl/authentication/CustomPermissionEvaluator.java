package com.africinvest.erp.service.impl.authentication;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import java.io.Serializable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;

public class CustomPermissionEvaluator implements PermissionEvaluator {

  @Autowired
  private SessionBean sessionBean;

  @Autowired
  private AIUserRepository userRepository;

  @Override
  public boolean hasPermission(Authentication authentication, Object targetDomainObject,
      Object permission) {

    AIUser user = userRepository.findById(sessionBean.getUserId()).orElse(null);
    for (Role userRole : user.getRoles()) {
      for (Operation operation : userRole.getOperations()) {
        if (operation.getOperation().equalsIgnoreCase(permission.toString())) {
          return true;
        }
      }
    }
    return false;
  }

  @Override
  public boolean hasPermission(Authentication authentication, Serializable targetId,
      String targetType,
      Object permission) {
    // TODO Auto-generated method stub
    return false;
  }

}
