package com.africinvest.erp.aspects;

import org.slf4j.MDC;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class TraceIdInterceptor implements HandlerInterceptor {

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
      Object handler) {
    String traceId = MDC.get("traceId");
    if (traceId != null) {
      response.setHeader("X-Trace-Id", traceId);
    }
    return true;
  }

  @Override
  public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
      Object handler, Exception ex) {
    String traceId = MDC.get("traceId");
    if (traceId != null) {
      response.setHeader("X-Trace-Id", traceId);
    }
  }
}
