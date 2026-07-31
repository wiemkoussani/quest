package com.africinvest.erp.service.impl.authentication;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.stereotype.Service;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Service
public class AccessDeniedHandler extends AccessDeniedHandlerImpl {


  @Override
  public void handle(HttpServletRequest request, HttpServletResponse response,
                     AccessDeniedException e) throws IOException, ServletException {
    Authentication auth = SecurityContextHolder.getContext()
        .getAuthentication();


    super.handle(request, response, e);
  }
}
