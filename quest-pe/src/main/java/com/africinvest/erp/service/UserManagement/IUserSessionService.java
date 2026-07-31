package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.dto.userManagement.UserSessionDto;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

public interface IUserSessionService {

  void saveUserSession(AIUser user, String token, String ipAddress, HttpServletRequest request);

  void saveCPUserSession(CompanyPortalUser user, String token, String ipAddress, HttpServletRequest request);

  List<UserSessionDto> getUserSessions(String username);

  String getLastUserToken(String username);

  List<UserSessionDto> getAllUserSessions();

  void deleteSessionById(Long id);

  void deleteSessionByToken(String token);

  boolean existsSessionByToken(String token);
}
