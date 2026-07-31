//package com.africinvest.erp.service.impl.authentication;
//
//import java.util.List;
//
//import jakarta.servlet.http.Cookie;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.security.authentication.AuthenticationServiceException;
//import org.springframework.security.authentication.LockedException;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.AuthenticationException;
//import org.springframework.security.web.authentication.AuthenticationFailureHandler;
//import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//import com.africinvest.erp.domain.AIUser;
//import com.africinvest.erp.exception.UserNotFoundException;
//import com.africinvest.erp.service.AIUserService;
//
/// /@Component
//public class CustomAuthenticationFilter extends UsernamePasswordAuthenticationFilter {
//
////	@Autowired
//	private AIUserService userService;
//
//	@Autowired
//	private CustomAuthProvider customAuthProvider;
//
//	final static Logger logger = LoggerFactory.getLogger(CustomAuthenticationFilter.class);
//
//	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
//			throws AuthenticationException {
//		if (!request.getMethod().equals("POST")) {
//			throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
//		} else {
//			String username = obtainUsername(request);
//
//			if (username == null) {
//				username = "";
//			}
//			username = username.trim();
//			AIUser user = (AIUser) userService.loadUserByUsername(username);
//
//			if (user != null) {
//				if (user.isLocked()) {
//					throw new LockedException("Locked Account");
//				}
//				List<String> trustedHosts = userService.getKnownHostsForUser(user);
//				Cookie[] cookies = request.getCookies();
//				boolean isHostKnown = false;
//				if (cookies != null) {
//					for (Cookie cookie : cookies) {
//						if (trustedHosts.contains(cookie.getValue()) && cookie.getName().startsWith("africinvest")) {
//							isHostKnown = true;
//							break;
//						}
//					}
//				}
//				if (false && !isHostKnown) {
//					try {
//						userService.lockUserAccount(username);
//						throw new LockedException("Locked Account");
//					} catch (UserNotFoundException ex) {
//						logger.error("Cannot find a user with username=" + username, ex);
//					}
//				}
//			}
//		}
//		return super.attemptAuthentication(request, response);
//	}
//
//	@Override
//	@Autowired
//	public void setAuthenticationFailureHandler(
//			@Qualifier("customAuthFailureHandler") AuthenticationFailureHandler failureHandler) {
//		super.setAuthenticationFailureHandler(failureHandler);
//	}
//
////	@Override
////	@Autowired
////	public void setAuthenticationManager(AuthenticationManager authenticationManager) {
////		super.setAuthenticationManager(customAuthProvider);
////  }
//
//	@Override
//	protected String obtainUsername(HttpServletRequest request) {
//		return super.obtainUsername(request);
//	}
//
//	@Override
//	protected String obtainPassword(HttpServletRequest request) {
//		return super.obtainPassword(request);
//	}
//
//	@Override
//	public void setUsernameParameter(String usernameParameter) {
//		// TODO Auto-generated method stub
//		super.setUsernameParameter(usernameParameter);
//	}
//
//	@Override
//	public void setPasswordParameter(String passwordParameter) {
//		// TODO Auto-generated method stub
//		super.setPasswordParameter(passwordParameter);
//	}
//
//	@Override
//	public void setAuthenticationSuccessHandler(
//			@Qualifier("customAuthSuccessHandler") AuthenticationSuccessHandler successHandler) {
//		// TODO Auto-generated method stub
//		super.setAuthenticationSuccessHandler(successHandler);
//	}
//
//}
