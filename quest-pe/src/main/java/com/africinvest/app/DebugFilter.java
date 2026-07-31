package com.africinvest.app;


import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

//@Component
public class DebugFilter implements Filter {

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    System.out.println("=== DEBUG FILTER ===");
    System.out.println("URI: " + req.getRequestURI());
    System.out.println("Method: " + req.getMethod());
    System.out.println("ServletPath: " + req.getServletPath());
    System.out.println("PathInfo: " + req.getPathInfo());
    System.out.println("====================");
    chain.doFilter(request, response);
  }
}
