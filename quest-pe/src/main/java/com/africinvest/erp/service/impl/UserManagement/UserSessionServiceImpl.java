package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.erp.converters.mappers.IUserSessionMapper;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.domain.userManagement.UserSession;
import com.africinvest.erp.dto.userManagement.UserSessionDto;
import com.africinvest.erp.repository.userManagement.IUserSessionRepository;
import com.africinvest.erp.service.UserManagement.IUserSessionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ua_parser.Client;
import ua_parser.Parser;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.function.BiConsumer;

@Service
@AllArgsConstructor
public class UserSessionServiceImpl implements IUserSessionService {

  private final IUserSessionRepository userSessionRepository;
  private final IUserSessionMapper userSessionMapper;

  @Override
  public void saveUserSession(AIUser user, String token, String ipAddress, HttpServletRequest request) {
    saveSessionInternal(user, token, ipAddress, request, UserSession::setUser);
  }

  @Override
  public void saveCPUserSession(CompanyPortalUser user, String token, String ipAddress, HttpServletRequest request) {
    saveSessionInternal(user, token, ipAddress, request, UserSession::setCpUser);
  }

  private <T> void saveSessionInternal(T user, String token, String ipAddress,
                                       HttpServletRequest request, BiConsumer<UserSession, T> userSetter) {
    UserSession session = new UserSession();
    userSetter.accept(session, user);
    session.setToken(token);
    session.setIpAddress(ipAddress);
    session.setBrowserName(getBrowserName(request));
    session.setCreatedAt(new Date());

    userSessionRepository.save(session);
  }

  private String getBrowserName(HttpServletRequest request) {
    String userAgentHeader = request.getHeader("User-Agent");
    Client client = new Parser().parse(userAgentHeader);
    return "%s %s".formatted(client.userAgent.family, client.userAgent.major);
  }

  @Override
  public List<UserSessionDto> getUserSessions(String username) {
    List<UserSession> userSessions = userSessionRepository.findByUser_Login(username);
    return userSessionMapper.toUserSessionDtos(userSessions);
  }
  @Override
  public String getLastUserToken(String username) {
    return userSessionRepository.findTopByUser_LoginOrderByCreatedAtDesc(username).getToken();
  }

  @Override
  public List<UserSessionDto> getAllUserSessions() {
    List<UserSession> userSessions = userSessionRepository.findAllByUserNotNull();
    return userSessionMapper.toUserSessionDtos(userSessions);
  }

  @Override
  public void deleteSessionByToken(String token) {
    userSessionRepository.deleteUserSessionByToken(token);
  }

  @Override
  public boolean existsSessionByToken(String token) {
    return userSessionRepository.existsByToken(token);
  }

  @Override
  public void deleteSessionById(Long id) {
    userSessionRepository.deleteById(id);
  }


}
