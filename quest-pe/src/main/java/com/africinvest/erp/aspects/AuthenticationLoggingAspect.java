package com.africinvest.erp.aspects;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.impl.authentication.CustomLogoutHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Aspect
@Component
@AllArgsConstructor
public class AuthenticationLoggingAspect {

  public static final int REQUEST_ARG_INDEX = 0;
  public static final int HTTP_RESPONSE_ARG_INDEX = 1;
  public static final int AUTH_TOKEN_ARG_INDEX = 2;

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private AIUserRepository userRepository;

  @Around("execution(* com.africinvest.erp.service.impl.authentication.CustomAuthSuccessHandler.onAuthenticationSuccess(..))")
  public void aroundS(ProceedingJoinPoint joinPoint) {
    HttpServletRequest request = (HttpServletRequest) joinPoint.getArgs()[REQUEST_ARG_INDEX];
    HttpServletResponse response = (HttpServletResponse) joinPoint.getArgs()[HTTP_RESPONSE_ARG_INDEX];
    UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = (UsernamePasswordAuthenticationToken) joinPoint
        .getArgs()[AUTH_TOKEN_ARG_INDEX];
    try {
      joinPoint.proceed();
      Object principal = usernamePasswordAuthenticationToken.getPrincipal();
      AIUser aiUser = null;
      String username = null;

      if (principal instanceof AIUser IAUser) {
        aiUser = IAUser;
      } else if (principal instanceof UserDetails userDetails) {
        username = userDetails.getUsername();
        aiUser = this.userRepository.findByLogin(username);
      } else if (principal instanceof String string) {
        username = string;
        aiUser = this.userRepository.findByLogin(username);
      }

      SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy.MM.dd HH:mm:ss z");
      String lastTimeAuth = "";
      if (aiUser != null && aiUser.getLastLoginDate() != null) {
        lastTimeAuth = dateFormat.format(aiUser.getLastLoginDate());
      }
      String setCookie = response.getHeader("Set-Cookie");
      logger.info(" *** [" + request.getHeader("X-FORWARDED-FOR") + "]" + " *** [QuestERP-Success]"
          + " *** ["
          + request.getParameter("username") + "]" + " *** ["
          + StringUtils.substringBetween(setCookie, "JSESSIONID=", ";") + "]" + " *** ["
          + lastTimeAuth
          + "]");
    } catch (Throwable throwable) {
      logger.error("An error occurred", throwable);
    }

    // logger.info("Enter: {}.{}() with argument[s] = {}",
    // joinPoint.getTarget().toString(), joinPoint.getKind(),
    // joinPoint.getStaticPart().toLongString()
    // ,joinPoint.getSignature().getDeclaringTypeName(),
    // joinPoint.getSignature().getName(), Arrays.toString(joinPoint.getArgs()));
  }

  @Around("execution(* com.africinvest.erp.service.impl.authentication.CustomAuthFailureHandler.onAuthenticationFailure(..))")
  public void aroundF(ProceedingJoinPoint joinPoint) {
    HttpServletRequest request = (HttpServletRequest) joinPoint.getArgs()[0];
    HttpServletResponse response = (HttpServletResponse) joinPoint.getArgs()[1];
    try {
      joinPoint.proceed();
      String setCookie = response.getHeader("Set-Cookie");
      logger.info(" *** [" + request.getHeader("X-FORWARDED-FOR") + "]" + " *** [QuestERP-Failure]"
          + " *** ["
          + request.getParameter("username") + "]");
    } catch (Throwable throwable) {
      logger.error("An error occurred", throwable);
    }
  }

  @Around("execution(* com.africinvest.erp.service.impl.authentication.CustomLogoutHandler.logout(..))")
  public void aroundL(ProceedingJoinPoint joinPoint) {
    HttpServletRequest request = (HttpServletRequest) joinPoint.getArgs()[0];
    HttpServletResponse response = (HttpServletResponse) joinPoint.getArgs()[1];
    try {
      request.getUserPrincipal();
      SessionBean sessionBean = ((CustomLogoutHandler) joinPoint.getThis()).getSessionBean();
      AIUser aiUser = sessionBean.getUser();
      String userLogin = aiUser == null ? "User" : aiUser.getLogin();
      joinPoint.proceed();
      String sessionId = request.getRequestedSessionId();
      logger.info(" *** [" + request.getHeader("X-FORWARDED-FOR") + "]" + " *** [QuestERP-Logout]"
          + " *** ["
          + userLogin + "]" + " *** [" + sessionId + "]");
    } catch (Throwable throwable) {
      logger.error("An error occurred", throwable);
    }
  }
}
