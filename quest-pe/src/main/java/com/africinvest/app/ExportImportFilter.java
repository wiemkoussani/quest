package com.africinvest.app;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.service.UserManagement.AIUserService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;

//@Component
public class ExportImportFilter implements Filter {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  private AIUserService userService;

  private SessionBean sessionBean;

  public ExportImportFilter(SessionBean sessionBean, AIUserService userService) {
    this.sessionBean = sessionBean;
    this.userService = userService;
  }

  @Override
  public void init(FilterConfig filterConfig) throws ServletException {

  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    if (sessionBean.getUser() == null) {
      HttpServletRequest req = (HttpServletRequest) request;
      HttpServletResponse res = (HttpServletResponse) response;
      String xAuth = req.getHeader("Authorization");
      System.out.println("Auth header " + xAuth);
      String[] values = null;
      String userName = null;
      String password = null;
      if (xAuth != null && xAuth.toLowerCase().startsWith("basic")) {
        // Authorization: Basic base64credentials
        String base64Credentials = xAuth.substring("Basic".length()).trim();
        byte[] credDecoded = Base64.getDecoder()
            .decode(base64Credentials.getBytes(StandardCharsets.ISO_8859_1));
        String credentials = new String(credDecoded, StandardCharsets.UTF_8);
        // credentials = username:password
        System.out.println("credentiels " + credentials);
        userName = credentials.split(":")[0];
        password = credentials.split(":")[1];

      }
//      System.out.println("username " + userName);
//      final AIUser user = (AIUser) userService.loadUserByUsername(userName);
//      System.out.println(user);
//      sessionBean.setUser(user);
      UserDetails userDetails = userService.loadUserByUsername(userName);
      UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
          new UsernamePasswordAuthenticationToken(userDetails, null,
              userDetails.getAuthorities());
      usernamePasswordAuthenticationToken
          .setDetails(new WebAuthenticationDetailsSource().buildDetails(
              (HttpServletRequest) request));
      SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);

    }

    chain.doFilter(request, response);
  }

  @Override
  public void destroy() {

  }
}
