package com.africinvest.app;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorsFilter implements Filter {

  /**
   * Do Filter on every http-request.
   */
  @Override
  public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
      throws IOException, ServletException {

    HttpServletRequest request = (HttpServletRequest) req;
    HttpServletResponse response = (HttpServletResponse) res;

    response.setHeader("Access-Control-Allow-Origin", request.getHeader("Origin"));
    response.setHeader("Access-Control-Allow-Credentials", "true");
    response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
    response.setHeader("Access-Control-Max-Age", "3600");

    String requestHeaders = request.getHeader("Access-Control-Request-Headers");
    if (requestHeaders != null) {
      response.setHeader("Access-Control-Allow-Headers", requestHeaders);
    } else {
      response.setHeader("Access-Control-Allow-Headers",
          "authorization, content-type, access_token, responseType, X-Screenlocked");
    }

    response.setHeader("Access-Control-Expose-Headers", "X-Screenlocked");

    if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
      response.setStatus(HttpServletResponse.SC_OK);
      return;
    }

    if ("websocket".equalsIgnoreCase(request.getHeader("Upgrade"))) {
      chain.doFilter(req, res);
      return;
    }

    chain.doFilter(req, res);
  }

  /**
   * Destroy method
   */
  @Override
  public void destroy() {
  }

  /**
   * Initialize CORS filter
   */
  @Override
  public void init(FilterConfig arg0) throws ServletException {
  }
}
