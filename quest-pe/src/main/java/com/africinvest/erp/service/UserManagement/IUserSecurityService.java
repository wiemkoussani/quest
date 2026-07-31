package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.userManagement.AIUserListViewDto;
import com.africinvest.erp.dto.userManagement.AIUserPasswordDto;
import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
import com.africinvest.erp.exception.PasswordNotMatchedException;
import com.africinvest.erp.exception.UnchangedPasswordException;
import com.africinvest.erp.exception.UserNotFoundException;
import java.security.Principal;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.transaction.annotation.Transactional;

public interface IUserSecurityService {

  Boolean validatePassword(HttpServletRequest request, HttpServletResponse response, String password, Principal principal);

  void lockScreen(HttpServletRequest request, HttpServletResponse response);

  void updatePasswordHistory(AIUser savedUser, String generatedPassword, boolean mustChangePassword);

  boolean isPasswordChangeRequiredOnFirstUse();

  @Transactional
  AIUserProfileViewDto sendNewCredentials(AIUserProfileViewDto profile);

  void handleTemporaryAccess(AIUserProfileViewDto profile, AIUser user);

  String setEmailAndSendPassword(AIUserProfileViewDto profile, AIUser user);

  void lockUser(List<AIUserListViewDto> UsersToLock) throws UserNotFoundException;

  String generateDefaultPasswordForUserAccount();

  List<String> resetPassword(Principal principal, AIUserPasswordDto passwordDto)
      throws UserNotFoundException, PasswordNotMatchedException, UnchangedPasswordException;
}
